package com.eventplanner.feedbackservice.service;

import com.eventplanner.feedbackservice.domain.EventSnapshot;
import com.eventplanner.feedbackservice.repository.EventSnapshotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventSnapshotServiceTest {

    @Mock
    private EventSnapshotRepository snapshotRepository;

    @InjectMocks
    private EventSnapshotService eventSnapshotService;

    @Test
    void addEvent_ShouldCreateSnapshot_WhenNotExisting() {
        Long eventId = 1L;
        LocalDateTime eventDate = LocalDateTime.now().plusDays(1);
        boolean cancelled = false; // Nieuwe testwaarde

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.empty());

        eventSnapshotService.addEvent(eventId, eventDate, cancelled);

        ArgumentCaptor<EventSnapshot> captor = ArgumentCaptor.forClass(EventSnapshot.class);
        verify(snapshotRepository, times(1)).save(captor.capture());

        EventSnapshot saved = captor.getValue();
        assertThat(saved.getEventId()).isEqualTo(eventId);
        assertThat(saved.getEventDate()).isEqualTo(eventDate);
        assertThat(saved.isCancelled()).isEqualTo(cancelled); // Verifieer ook de status!
    }

    @Test
    void addEvent_ShouldUpdateSnapshot_WhenAlreadyExists() {
        Long eventId = 2L;
        LocalDateTime newDate = LocalDateTime.now().plusDays(2);
        boolean newCancelledStatus = true; // Test een update naar 'cancelled'

        EventSnapshot existing = new EventSnapshot();
        existing.setEventId(eventId);
        existing.setEventDate(LocalDateTime.now());
        existing.setCancelled(false);

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.of(existing));

        eventSnapshotService.addEvent(eventId, newDate, newCancelledStatus);

        ArgumentCaptor<EventSnapshot> captor = ArgumentCaptor.forClass(EventSnapshot.class);
        verify(snapshotRepository, times(1)).save(captor.capture());

        EventSnapshot updated = captor.getValue();
        assertThat(updated.getEventDate()).isEqualTo(newDate);
        assertThat(updated.isCancelled()).isTrue();
    }

    @Test
    void get_ShouldReturnSnapshot_WhenExists() {
        Long eventId = 3L;
        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.of(snapshot));

        EventSnapshot result = eventSnapshotService.get(eventId);

        assertThat(result).isNotNull();
        assertThat(result.getEventId()).isEqualTo(eventId);
    }

    @Test
    void get_ShouldReturnNull_WhenNotExists() {
        Long eventId = 4L;
        when(snapshotRepository.findById(eventId)).thenReturn(Optional.empty());

        EventSnapshot result = eventSnapshotService.get(eventId);

        assertThat(result).isNull();
    }
}