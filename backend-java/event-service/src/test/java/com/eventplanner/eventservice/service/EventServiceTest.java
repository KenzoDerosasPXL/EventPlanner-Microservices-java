package com.eventplanner.eventservice.service;

import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.eventservice.api.request.EventRequest;
import com.eventplanner.eventservice.domain.Event;
import com.eventplanner.eventservice.repository.EventRepository;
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
import java.util.List;
import java.util.Optional;
import com.eventplanner.common.EventCancelled;
import com.eventplanner.common.EventCreated;
import com.eventplanner.common.EventUpdated;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private EventService eventService;

    // ---------- createEvent ----------

    @Test
    void createEvent_ShouldSaveMapAndPublishCreated() {
        LocalDateTime date = LocalDateTime.now().plusDays(1);
        EventRequest request = new EventRequest();
        request.setTitle("Title");
        request.setDescription("Desc");
        request.setDate(date);
        request.setLocation("PXL");
        request.setCapacity(50);
        request.setOrganizer("Kenzo");

        Event saved = new Event();
        saved.setId(10L);
        saved.setTitle("Title");
        saved.setDescription("Desc");
        saved.setDate(date);
        saved.setLocation("PXL");
        saved.setCapacity(50);
        saved.setOrganizer("Kenzo");
        saved.setCancelled(false);

        when(eventRepository.save(any(Event.class))).thenReturn(saved);

        EventDTO dto = eventService.createEvent(request);

        // Verify repository save
        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());
        Event toSave = captor.getValue();

        assertThat(toSave.getTitle()).isEqualTo("Title");
        assertThat(toSave.getDescription()).isEqualTo("Desc");
        assertThat(toSave.getDate()).isEqualTo(date);
        assertThat(toSave.getLocation()).isEqualTo("PXL");
        assertThat(toSave.getCapacity()).isEqualTo(50);
        assertThat(toSave.getOrganizer()).isEqualTo("Kenzo");

        // Verify publisher called with correct eventCreated
        ArgumentCaptor<EventCreated> createdCaptor = ArgumentCaptor.forClass(EventCreated.class);
        verify(eventPublisher, times(1)).publishEventCreated(createdCaptor.capture());
        EventCreated published = createdCaptor.getValue();
        assertThat(published.getEventId()).isEqualTo(10L);
        assertThat(published.getCapacity()).isEqualTo(50);

        // Verify DTO mapping
        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getTitle()).isEqualTo("Title");
        assertThat(dto.getDescription()).isEqualTo("Desc");
        assertThat(dto.getDate()).isEqualTo(date);
        assertThat(dto.getLocation()).isEqualTo("PXL");
        assertThat(dto.getCapacity()).isEqualTo(50);
        assertThat(dto.getOrganizer()).isEqualTo("Kenzo");
        assertThat(dto.getCancelled()).isFalse();
    }

    // ---------- getAllEvents ----------

    @Test
    void getAllEvents_ShouldReturnMappedDTOs() {
        Event e = new Event();
        e.setId(1L);
        e.setTitle("E1");
        e.setDescription("Desc");
        e.setDate(LocalDateTime.now().plusDays(1));
        e.setLocation("PXL");
        e.setCapacity(100);
        e.setOrganizer("Kenzo");
        e.setCancelled(false);

        when(eventRepository.findAll()).thenReturn(List.of(e));

        List<EventDTO> result = eventService.getAllEvents();

        assertThat(result).hasSize(1);
        EventDTO dto = result.get(0);
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getTitle()).isEqualTo("E1");
        assertThat(dto.getDescription()).isEqualTo("Desc");
        assertThat(dto.getLocation()).isEqualTo("PXL");
        assertThat(dto.getCapacity()).isEqualTo(100);
        assertThat(dto.getOrganizer()).isEqualTo("Kenzo");
        assertThat(dto.getCancelled()).isFalse();
    }

    @Test
    void getAllEvents_ShouldReturnEmptyList_WhenNoEvents() {
        when(eventRepository.findAll()).thenReturn(Collections.emptyList());

        List<EventDTO> result = eventService.getAllEvents();

        assertThat(result).isEmpty();
    }

    // ---------- getEventById ----------

    @Test
    void getEventById_ShouldReturnDTO_WhenFound() {
        Event e = new Event();
        e.setId(2L);
        e.setTitle("Event");
        when(eventRepository.findById(2L)).thenReturn(Optional.of(e));

        EventDTO dto = eventService.getEventById(2L);

        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getTitle()).isEqualTo("Event");
    }

    @Test
    void getEventById_ShouldThrowNotFound_WhenMissing() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.getEventById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    // ---------- updateEvent ----------

    @Test
    void updateEvent_ShouldUpdateSavePublishUpdated_WhenFound() {
        Long id = 3L;
        Event existing = new Event();
        existing.setId(id);
        existing.setTitle("Old");
        existing.setCapacity(10);

        when(eventRepository.findById(id)).thenReturn(Optional.of(existing));

        EventRequest req = new EventRequest();
        req.setTitle("New");
        req.setDescription("Desc");
        LocalDateTime date = LocalDateTime.now().plusDays(5);
        req.setDate(date);
        req.setLocation("NewLoc");
        req.setCapacity(20);
        req.setOrganizer("Org");

        Event saved = new Event();
        saved.setId(id);
        saved.setTitle("New");
        saved.setDescription("Desc");
        saved.setDate(date);
        saved.setLocation("NewLoc");
        saved.setCapacity(20);
        saved.setOrganizer("Org");
        saved.setCancelled(false);

        when(eventRepository.save(any(Event.class))).thenReturn(saved);

        EventDTO dto = eventService.updateEvent(id, req);

        // Verify entity updated and saved
        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());
        Event toSave = captor.getValue();
        assertThat(toSave.getTitle()).isEqualTo("New");
        assertThat(toSave.getCapacity()).isEqualTo(20);

        // Verify publisher called
        ArgumentCaptor<EventUpdated> updatedCaptor = ArgumentCaptor.forClass(EventUpdated.class);
        verify(eventPublisher).publishEventUpdated(updatedCaptor.capture());
        EventUpdated published = updatedCaptor.getValue();
        assertThat(published.getEventId()).isEqualTo(id);
        assertThat(published.getCapacity()).isEqualTo(20);

        // DTO mapping
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getTitle()).isEqualTo("New");
        assertThat(dto.getCapacity()).isEqualTo(20);
    }

    @Test
    void updateEvent_ShouldThrowRuntime_WhenNotFound() {
        Long id = 3L;
        EventRequest req = new EventRequest();
        req.setTitle("X");

        when(eventRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.updateEvent(id, req))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Event not found");

        verify(eventRepository, never()).save(any());
        verify(eventPublisher, never()).publishEventUpdated(any());
    }

    // ---------- cancelEvent ----------

    @Test
    void cancelEvent_ShouldSetCancelledAndPublishCancelled_WhenFound() {
        Long id = 4L;
        Event existing = new Event();
        existing.setId(id);
        existing.setCancelled(false);
        when(eventRepository.findById(id)).thenReturn(Optional.of(existing));

        Event saved = new Event();
        saved.setId(id);
        saved.setCancelled(true);
        when(eventRepository.save(any(Event.class))).thenReturn(saved);

        EventDTO dto = eventService.cancelEvent(id);

        // Verify save with cancelled = true
        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(captor.capture());
        Event toSave = captor.getValue();
        assertThat(toSave.isCancelled()).isTrue();

        // Verify publisher called
        ArgumentCaptor<EventCancelled> cancelledCaptor = ArgumentCaptor.forClass(EventCancelled.class);
        verify(eventPublisher).publishEventCancelled(cancelledCaptor.capture());
        EventCancelled published = cancelledCaptor.getValue();
        assertThat(published.getEventId()).isEqualTo(id);

        // DTO mapping
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getCancelled()).isTrue();
    }

    @Test
    void cancelEvent_ShouldThrowNotFound_WhenMissing() {
        Long id = 4L;
        when(eventRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.cancelEvent(id))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));

        verify(eventRepository, never()).save(any());
        verify(eventPublisher, never()).publishEventCancelled(any());
    }
}