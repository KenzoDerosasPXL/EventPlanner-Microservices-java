package com.eventplanner.eventservice.service;

import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.eventservice.api.request.EventRequest;
import com.eventplanner.eventservice.domain.Event;
import com.eventplanner.eventservice.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EventServiceTest {

    @Mock
    private EventRepository repository;

    @InjectMocks
    private EventService eventService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createEvent_ShouldReturnDTO() {
        EventRequest request = new EventRequest();
        request.setTitle("Title");
        request.setDescription("Desc");
        request.setDate(LocalDateTime.now().plusDays(1));
        request.setLocation("PXL");
        request.setCapacity(50);
        request.setOrganizer("Kenzo");

        Event savedEvent = new Event();
        savedEvent.setId(1L);
        savedEvent.setTitle(request.getTitle());
        savedEvent.setDescription(request.getDescription());
        savedEvent.setDate(request.getDate());
        savedEvent.setLocation(request.getLocation());
        savedEvent.setCapacity(request.getCapacity());
        savedEvent.setOrganizer(request.getOrganizer());

        when(repository.save(any(Event.class))).thenReturn(savedEvent);

        EventDTO dto = eventService.createEvent(request);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getTitle()).isEqualTo("Title");

        verify(repository, times(1)).save(any(Event.class));
    }

    @Test
    void getAllEvents_ShouldReturnList() {
        Event event1 = new Event();
        event1.setId(1L);
        event1.setTitle("E1");

        Event event2 = new Event();
        event2.setId(2L);
        event2.setTitle("E2");

        when(repository.findAll()).thenReturn(List.of(event1, event2));

        List<EventDTO> events = eventService.getAllEvents();

        assertThat(events).hasSize(2);
        assertThat(events.get(0).getTitle()).isEqualTo("E1");
        assertThat(events.get(1).getTitle()).isEqualTo("E2");

        verify(repository, times(1)).findAll();
    }

    @Test
    void getEventById_ShouldReturnDTO_WhenFound() {
        Event event = new Event();
        event.setId(1L);
        event.setTitle("Title");

        when(repository.findById(1L)).thenReturn(Optional.of(event));

        EventDTO dto = eventService.getEventById(1L);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getTitle()).isEqualTo("Title");

        verify(repository, times(1)).findById(1L);
    }

    @Test
    void getEventById_ShouldThrow_WhenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> eventService.getEventById(1L));

        verify(repository, times(1)).findById(1L);
    }

    @Test
    void updateEvent_ShouldReturnUpdatedDTO_WhenFound() {
        Event existing = new Event();
        existing.setId(1L);
        existing.setTitle("Old Title");

        EventRequest request = new EventRequest();
        request.setTitle("New Title");
        request.setDescription("Desc");
        request.setDate(LocalDateTime.now().plusDays(1));
        request.setLocation("PXL");
        request.setCapacity(50);
        request.setOrganizer("Kenzo");

        Event savedEvent = new Event();
        savedEvent.setId(1L);
        savedEvent.setTitle("New Title");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Event.class))).thenReturn(savedEvent);

        EventDTO dto = eventService.updateEvent(1L, request);

        assertThat(dto.getTitle()).isEqualTo("New Title");

        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(Event.class));
    }

    @Test
    void updateEvent_ShouldThrow_WhenNotFound() {
        EventRequest request = new EventRequest();
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> eventService.updateEvent(1L, request));

        verify(repository, times(1)).findById(1L);
        verify(repository, never()).save(any(Event.class));
    }

    @Test
    void cancelEvent_ShouldSetCancelledTrue_WhenFound() {
        Event existing = new Event();
        existing.setId(1L);
        existing.setCancelled(false);

        Event savedEvent = new Event();
        savedEvent.setId(1L);
        savedEvent.setCancelled(true);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Event.class))).thenReturn(savedEvent);

        EventDTO dto = eventService.cancelEvent(1L);

        assertThat(dto.isCancelled()).isTrue();

        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(existing);
    }

    @Test
    void cancelEvent_ShouldThrow_WhenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> eventService.cancelEvent(1L));

        verify(repository, times(1)).findById(1L);
        verify(repository, never()).save(any(Event.class));
    }
}
