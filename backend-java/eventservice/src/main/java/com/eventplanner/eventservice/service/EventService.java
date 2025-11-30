package com.eventplanner.eventservice.service;

import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.eventservice.api.event.EventCancelled;
import com.eventplanner.eventservice.api.event.EventCreated;
import com.eventplanner.eventservice.api.event.EventUpdated;
import com.eventplanner.eventservice.api.request.EventRequest;
import com.eventplanner.eventservice.domain.Event;
import com.eventplanner.eventservice.repository.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository repository;
    private final EventPublisher publisher;

    public EventService(EventRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    // Mapping van Request naar Entity
    private Event mapRequestToEvent(EventRequest request) {
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setDate(request.getDate());
        event.setLocation(request.getLocation());
        event.setCapacity(request.getCapacity());
        event.setOrganizer(request.getOrganizer());
        return event;
    }

    // Mapping van Entity naar DTO
    private EventDTO mapEventToDTO(Event event) {
        EventDTO dto = new EventDTO();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setDate(event.getDate());
        dto.setLocation(event.getLocation());
        dto.setCapacity(event.getCapacity());
        dto.setOrganizer(event.getOrganizer());
        dto.setCancelled(event.isCancelled());
        return dto;
    }

    // Create
    public EventDTO createEvent(EventRequest request) {
        Event event = mapRequestToEvent(request);
        Event saved = repository.save(event);

        // Publish event-created
        publisher.publishEventCreated(new EventCreated(saved.getId(), saved.getCapacity()));

        return mapEventToDTO(saved);
    }

    // Get all
    public List<EventDTO> getAllEvents() {
        return repository.findAll().stream()
                .map(this::mapEventToDTO)
                .collect(Collectors.toList());
    }

    // Get by id
    public EventDTO getEventById(Long id) {
        return repository.findById(id)
                .map(this::mapEventToDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    // Update
    public EventDTO updateEvent(Long id, EventRequest request) {
        return repository.findById(id)
                .map(event -> {
                    event.setTitle(request.getTitle());
                    event.setDescription(request.getDescription());
                    event.setDate(request.getDate());
                    event.setLocation(request.getLocation());
                    event.setCapacity(request.getCapacity());
                    event.setOrganizer(request.getOrganizer());
                    Event saved = repository.save(event);

                    // Publish event-updated
                    publisher.publishEventUpdated(new EventUpdated(saved.getId(), saved.getCapacity()));

                    return mapEventToDTO(saved);
                })
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    // Cancel
    public EventDTO cancelEvent(Long id) {
        Event event = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        event.setCancelled(true);
        Event saved = repository.save(event);

        // Publish event-cancelled
        publisher.publishEventCancelled(new EventCancelled(saved.getId()));

        return mapEventToDTO(saved);
    }
}
