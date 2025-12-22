package com.eventplanner.feedbackservice.service;

import com.eventplanner.feedbackservice.domain.EventSnapshot;
import com.eventplanner.feedbackservice.repository.EventSnapshotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.empty());

        eventSnapshotService.addEvent(eventId);

        ArgumentCaptor<EventSnapshot> captor = ArgumentCaptor.forClass(EventSnapshot.class);
        verify(snapshotRepository, times(1)).save(captor.capture());

        EventSnapshot saved = captor.getValue();
        assertThat(saved.getEventId()).isEqualTo(eventId);
    }

    @Test
    void addEvent_ShouldNotCreateNewSnapshot_WhenAlreadyExists() {
        Long eventId = 2L;
        EventSnapshot existing = new EventSnapshot();
        existing.setEventId(eventId);

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.of(existing));

        eventSnapshotService.addEvent(eventId);

        // save should never be called because snapshot already exists
        verify(snapshotRepository, never()).save(any(EventSnapshot.class));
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