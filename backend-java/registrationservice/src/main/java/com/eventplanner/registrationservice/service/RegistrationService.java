package com.eventplanner.registrationservice.service;

import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.registrationservice.api.dto.RegistrationDTO;
import com.eventplanner.registrationservice.api.request.RegistrationRequest;
import com.eventplanner.registrationservice.config.EventClient;
import com.eventplanner.registrationservice.domain.Registration;
import com.eventplanner.registrationservice.exception.RegistrationNotFoundException;
import com.eventplanner.registrationservice.repository.RegistrationRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    private final RegistrationRepository repository;
    private final EventClient eventClient;

    public RegistrationService(RegistrationRepository repository, EventClient eventClient) {
        this.repository = repository;
        this.eventClient = eventClient;
    }

    private Registration mapRequestToEntity(RegistrationRequest request) {
        Registration registration = new Registration();
        registration.setFirstName(request.getFirstName());
        registration.setLastName(request.getLastName());
        registration.setEmail(request.getEmail());
        registration.setComment(request.getComment());
        registration.setRegisteredAt(request.getRegisteredAt() != null ? request.getRegisteredAt() : LocalDateTime.now());
        registration.setEventId(request.getEventId());
        return registration;
    }

    private RegistrationDTO mapEntityToDTO(Registration registration) {
        return new RegistrationDTO(
                registration.getId(),
                registration.getFirstName(),
                registration.getLastName(),
                registration.getEmail(),
                registration.getRegisteredAt(),
                registration.getComment(),
                registration.getEventId(),
                registration.isCanceled()
        );
    }

    public RegistrationDTO createRegistration(RegistrationRequest request) {
        if (repository.existsByEmailAndEventIdAndCanceledFalse(request.getEmail(), request.getEventId())) {
            throw new IllegalArgumentException("Email already registered for this event");
        }
        // Check event
        EventDTO event;
        try {
            event = eventClient.getEventById(request.getEventId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error fetching event");
        }

        if (event.getCancelled()) {
            throw new IllegalArgumentException("Cannot register for a cancelled event");
        }
        if (repository.countByEventIdAndCanceledFalse(event.getId()) >= event.getCapacity()) {
            throw new IllegalArgumentException("Event is full");
        }

        // Create registration
        Registration registration = mapRequestToEntity(request);
        Registration saved = repository.save(registration);
        return mapEntityToDTO(saved);
    }


    public List<RegistrationDTO> getAllRegistrations() {
        return repository.findAll().stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }

    public RegistrationDTO getRegistrationById(Long id) {
        return repository.findById(id)
                .map(this::mapEntityToDTO)
                .orElseThrow(() -> new RegistrationNotFoundException(id));
    }

    public RegistrationDTO updateRegistration(Long id, RegistrationRequest request) {
        return repository.findById(id)
                .map(registration -> {
                    registration.setFirstName(request.getFirstName());
                    registration.setLastName(request.getLastName());
                    registration.setEmail(request.getEmail());
                    registration.setComment(request.getComment());
                    registration.setRegisteredAt(request.getRegisteredAt() != null ? request.getRegisteredAt() : LocalDateTime.now());
                    Registration saved = repository.save(registration);
                    return mapEntityToDTO(saved);
                })
                .orElseThrow(() -> new RegistrationNotFoundException(id));
    }

    public void cancelRegistration(Long id) {
        Registration registration = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registration not found"));

        registration.setCanceled(true); // mark as canceled
        repository.save(registration);  // save the updated entity
    }
}
