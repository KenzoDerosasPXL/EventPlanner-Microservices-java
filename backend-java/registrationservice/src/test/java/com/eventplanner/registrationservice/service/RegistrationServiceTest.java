package com.eventplanner.registrationservice.service;

import com.eventplanner.common.EventDTO;
import com.eventplanner.registrationservice.api.dto.RegistrationDTO;
import com.eventplanner.registrationservice.api.dto.RegistrationStatusDTO;
import com.eventplanner.registrationservice.api.request.RegistrationRequest;
import com.eventplanner.registrationservice.config.EventClient;
import com.eventplanner.registrationservice.domain.EventSnapshot;
import com.eventplanner.registrationservice.domain.Registration;
import com.eventplanner.registrationservice.exception.RegistrationNotFoundException;
import com.eventplanner.registrationservice.repository.RegistrationRepository;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private EventClient eventClient;

    @Mock
    private EventSnapshotService snapshotService;

    @InjectMocks
    private RegistrationService registrationService;

    // ---------- createRegistration ----------

    @Test
    void createRegistration_ShouldSaveAndReturnDTO_WhenNoDuplicateAndEventOkAndNotFull() {
        Long eventId = 1L;

        RegistrationRequest request = new RegistrationRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");
        request.setEventId(eventId);
        request.setRegisteredAt(null); // should default to now

        when(registrationRepository.existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId))
                .thenReturn(false);

        EventDTO eventDTO = new EventDTO();
        eventDTO.setId(eventId);
        eventDTO.setCapacity(100);
        eventDTO.setCancelled(false);
        eventDTO.setDate(LocalDateTime.now().plusMonths(1));
        when(eventClient.getEventById(eventId)).thenReturn(eventDTO);

        when(registrationRepository.countByEventIdAndCanceledFalse(eventId)).thenReturn(5L);

        when(registrationRepository.save(any(Registration.class)))
                .thenAnswer(invocation -> {
                    Registration r = invocation.getArgument(0);
                    r.setId(10L);
                    return r;
                });

        RegistrationDTO result = registrationService.createRegistration(request);

        verify(registrationRepository).existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId);
        verify(eventClient).getEventById(eventId);
        verify(registrationRepository).countByEventIdAndCanceledFalse(eventId);
        verify(registrationRepository).save(any(Registration.class));

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getEmail()).isEqualTo("john@example.com");
        assertThat(result.getEventId()).isEqualTo(eventId);
        assertThat(result.isCanceled()).isFalse();
        assertThat(result.getRegisteredAt()).isNotNull();
    }

    @Test
    void createRegistration_ShouldThrow_WhenEmailAlreadyRegisteredForEvent() {
        Long eventId = 1L;

        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("john@example.com");
        request.setEventId(eventId);

        when(registrationRepository.existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId))
                .thenReturn(true);

        assertThatThrownBy(() -> registrationService.createRegistration(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already registered for this event");

        verify(registrationRepository).existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId);
        verifyNoMoreInteractions(registrationRepository, eventClient, snapshotService);
    }

    @Test
    void createRegistration_ShouldThrowNotFound_WhenEventClientReturns404() {
        Long eventId = 1L;

        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("john@example.com");
        request.setEventId(eventId);

        when(registrationRepository.existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId))
                .thenReturn(false);

        // mock a NotFound exception
        FeignException.NotFound notFoundEx = mock(FeignException.NotFound.class);
        when(eventClient.getEventById(eventId)).thenThrow(notFoundEx);

        assertThatThrownBy(() -> registrationService.createRegistration(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Event not found")
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(org.springframework.http.HttpStatus.NOT_FOUND));

        verify(eventClient).getEventById(eventId);
        verify(registrationRepository, never()).save(any());
    }

    @Test
    void createRegistration_ShouldThrowInternalError_WhenEventClientFailsOther() {
        Long eventId = 1L;

        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("john@example.com");
        request.setEventId(eventId);

        when(registrationRepository.existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId))
                .thenReturn(false);

        FeignException ex = mock(FeignException.class);
        when(eventClient.getEventById(eventId)).thenThrow(ex);

        assertThatThrownBy(() -> registrationService.createRegistration(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Error fetching event")
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR));

        verify(eventClient).getEventById(eventId);
        verify(registrationRepository, never()).save(any());
    }

    @Test
    void createRegistration_ShouldThrow_WhenEventIsCancelled() {
        Long eventId = 1L;

        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("john@example.com");
        request.setEventId(eventId);

        when(registrationRepository.existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId))
                .thenReturn(false);

        EventDTO eventDTO = new EventDTO();
        eventDTO.setId(eventId);
        eventDTO.setCapacity(100);
        eventDTO.setCancelled(true);
        eventDTO.setDate(LocalDateTime.now().plusDays(1));
        when(eventClient.getEventById(eventId)).thenReturn(eventDTO);

        assertThatThrownBy(() -> registrationService.createRegistration(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot register for a cancelled event");

        verify(eventClient).getEventById(eventId);
        verify(registrationRepository, never()).save(any());
    }

    @Test
    void createRegistration_ShouldThrow_WhenEventIsFull() {
        Long eventId = 1L;

        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("john@example.com");
        request.setEventId(eventId);

        when(registrationRepository.existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId))
                .thenReturn(false);

        EventDTO eventDTO = new EventDTO();
        eventDTO.setId(eventId);
        eventDTO.setCapacity(10);
        eventDTO.setCancelled(false);
        eventDTO.setDate(LocalDateTime.now().plusDays(1));
        when(eventClient.getEventById(eventId)).thenReturn(eventDTO);

        when(registrationRepository.countByEventIdAndCanceledFalse(eventId)).thenReturn(10L);

        assertThatThrownBy(() -> registrationService.createRegistration(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Event is full");

        verify(registrationRepository, never()).save(any());
    }

    // ---------- getAllRegistrations ----------

    @Test
    void getAllRegistrations_ShouldMapEntitiesToDTOs() {
        Registration r = new Registration();
        r.setId(1L);
        r.setFirstName("A");
        r.setLastName("B");
        r.setEmail("a@example.com");
        r.setRegisteredAt(LocalDateTime.now());
        r.setEventId(2L);
        r.setCanceled(false);

        when(registrationRepository.findAll()).thenReturn(Collections.singletonList(r));

        var result = registrationService.getAllRegistrations();

        assertThat(result).hasSize(1);
        RegistrationDTO dto = result.get(0);
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getFirstName()).isEqualTo("A");
        assertThat(dto.getLastName()).isEqualTo("B");
        assertThat(dto.getEmail()).isEqualTo("a@example.com");
        assertThat(dto.getEventId()).isEqualTo(2L);
        assertThat(dto.isCanceled()).isFalse();
    }

    // ---------- getRegistrationById ----------

    @Test
    void getRegistrationById_ShouldReturnDTO_WhenFound() {
        Registration r = new Registration();
        r.setId(5L);
        r.setFirstName("John");
        r.setLastName("Doe");
        r.setEmail("john@example.com");
        r.setRegisteredAt(LocalDateTime.now());
        r.setEventId(3L);
        r.setCanceled(false);

        when(registrationRepository.findById(5L)).thenReturn(Optional.of(r));

        RegistrationDTO dto = registrationService.getRegistrationById(5L);

        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLastName()).isEqualTo("Doe");
        assertThat(dto.getEmail()).isEqualTo("john@example.com");
        assertThat(dto.getEventId()).isEqualTo(3L);
        assertThat(dto.isCanceled()).isFalse();
    }

    @Test
    void getRegistrationById_ShouldThrow_WhenNotFound() {
        when(registrationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> registrationService.getRegistrationById(99L))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    // ---------- updateRegistration ----------

    @Test
    void updateRegistration_ShouldUpdateAndReturnDTO_WhenFound() {
        Long id = 7L;
        Registration existing = new Registration();
        existing.setId(id);
        existing.setFirstName("Old");
        existing.setLastName("Name");
        existing.setEmail("old@example.com");
        existing.setRegisteredAt(LocalDateTime.now().minusDays(1));

        RegistrationRequest req = new RegistrationRequest();
        req.setFirstName("New");
        req.setLastName("Name");
        req.setEmail("new@example.com");
        req.setRegisteredAt(null); // should use now

        when(registrationRepository.findById(id)).thenReturn(Optional.of(existing));
        when(registrationRepository.save(any(Registration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegistrationDTO dto = registrationService.updateRegistration(id, req);

        ArgumentCaptor<Registration> captor = ArgumentCaptor.forClass(Registration.class);
        verify(registrationRepository).save(captor.capture());

        Registration saved = captor.getValue();
        assertThat(saved.getFirstName()).isEqualTo("New");
        assertThat(saved.getLastName()).isEqualTo("Name");
        assertThat(saved.getEmail()).isEqualTo("new@example.com");
        assertThat(saved.getRegisteredAt()).isNotNull();

        assertThat(dto.getFirstName()).isEqualTo("New");
        assertThat(dto.getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void updateRegistration_ShouldThrow_WhenNotFound() {
        Long id = 7L;
        RegistrationRequest req = new RegistrationRequest();
        req.setFirstName("X");

        when(registrationRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> registrationService.updateRegistration(id, req))
                .isInstanceOf(RegistrationNotFoundException.class);

        verify(registrationRepository, never()).save(any());
    }

    // ---------- cancelRegistration ----------

    @Test
    void cancelRegistration_ShouldSetCanceledTrue_WhenFound() {
        Long id = 5L;
        Registration existing = new Registration();
        existing.setId(id);
        existing.setCanceled(false);

        when(registrationRepository.findById(id)).thenReturn(Optional.of(existing));

        registrationService.cancelRegistration(id);

        ArgumentCaptor<Registration> captor = ArgumentCaptor.forClass(Registration.class);
        verify(registrationRepository).save(captor.capture());

        Registration saved = captor.getValue();
        assertThat(saved.isCanceled()).isTrue();
    }

    @Test
    void cancelRegistration_ShouldThrow404_WhenNotFound() {
        Long id = 99L;
        when(registrationRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> registrationService.cancelRegistration(id))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));

        verify(registrationRepository, never()).save(any());
    }

    // ---------- getAvailableSeats ----------

    @Test
    void getAvailableSeats_ShouldReturnRemainingSeats_WhenEventExistsAndNotCancelled() {
        Long eventId = 3L;
        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setCapacity(50);
        snapshot.setCancelled(false);

        when(snapshotService.get(eventId)).thenReturn(snapshot);
        when(registrationRepository.countByEventIdAndCanceledFalse(eventId)).thenReturn(20L);

        int result = registrationService.getAvailableSeats(eventId);

        assertThat(result).isEqualTo(30);
    }

    @Test
    void getAvailableSeats_ShouldThrowNotFound_WhenSnapshotNull() {
        Long eventId = 3L;
        when(snapshotService.get(eventId)).thenReturn(null);

        assertThatThrownBy(() -> registrationService.getAvailableSeats(eventId))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void getAvailableSeats_ShouldThrowNotFound_WhenEventCancelled() {
        Long eventId = 3L;
        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setCapacity(50);
        snapshot.setCancelled(true);

        when(snapshotService.get(eventId)).thenReturn(snapshot);

        assertThatThrownBy(() -> registrationService.getAvailableSeats(eventId))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    // ---------- getRegistrationStatus ----------

    @Test
    void getRegistrationStatus_ShouldReturnRegisteredTrue_WhenFound() {
        Long eventId = 4L;
        String email = "user@example.com";

        Registration r = new Registration();
        r.setId(11L);
        r.setEmail(email);
        r.setEventId(eventId);
        r.setCanceled(false);

        when(registrationRepository.findByEventIdAndEmailIgnoreCaseAndCanceledFalse(eventId, email))
                .thenReturn(Optional.of(r));

        RegistrationStatusDTO status = registrationService.getRegistrationStatus(eventId, email);

        assertThat(status.registered()).isTrue();
        assertThat(status.registrationId()).isEqualTo(11L);
    }

    @Test
    void getRegistrationStatus_ShouldReturnRegisteredFalse_WhenNotFound() {
        Long eventId = 4L;
        String email = "user@example.com";

        when(registrationRepository.findByEventIdAndEmailIgnoreCaseAndCanceledFalse(eventId, email))
                .thenReturn(Optional.empty());

        RegistrationStatusDTO status = registrationService.getRegistrationStatus(eventId, email);

        assertThat(status.registered()).isFalse();
        assertThat(status.registrationId()).isNull();
    }

    @Test
    void createRegistration_ShouldThrowBadRequest_WhenEventIsInPast() {
        Long eventId = 1L;
        RegistrationRequest request = new RegistrationRequest();
        request.setEmail("john@example.com");
        request.setEventId(eventId);

        when(registrationRepository.existsByEmailAndEventIdAndCanceledFalse("john@example.com", eventId))
                .thenReturn(false);

        // Maak een event aan met een datum in het verleden
        EventDTO eventDTO = new EventDTO();
        eventDTO.setId(eventId);
        eventDTO.setDate(LocalDateTime.now().minusDays(1)); // Gisteren
        eventDTO.setCancelled(false);

        when(eventClient.getEventById(eventId)).thenReturn(eventDTO);

        assertThatThrownBy(() -> registrationService.createRegistration(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Registration failed: This event already took place");

        verify(registrationRepository, never()).save(any());
    }
}