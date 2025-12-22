package com.eventplanner.registrationservice.service;

import com.eventplanner.registrationservice.domain.EventSnapshot;
import com.eventplanner.registrationservice.domain.Registration;
import com.eventplanner.registrationservice.repository.EventSnapshotRepository;
import com.eventplanner.registrationservice.repository.RegistrationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventSnapshotServiceTest {

    @Mock
    private EventSnapshotRepository snapshotRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @InjectMocks
    private EventSnapshotService service;

    // ---------- updateSnapshot (event not cancelled, no overflow) ----------

    @Test
    void updateSnapshot_ShouldCreateNewSnapshot_WhenNotExisting_AndNotCancelled_NoOverflow() {
        Long eventId = 1L;
        int capacity = 10;
        boolean cancelled = false;

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.empty());
        when(registrationRepository.countByEventIdAndCanceledFalse(eventId)).thenReturn(5L);

        service.updateSnapshot(eventId, capacity, cancelled);

        ArgumentCaptor<EventSnapshot> captor = ArgumentCaptor.forClass(EventSnapshot.class);
        verify(snapshotRepository, times(1)).save(captor.capture());

        EventSnapshot saved = captor.getValue();
        assertThat(saved.getEventId()).isEqualTo(eventId);
        assertThat(saved.getCapacity()).isEqualTo(capacity);
        assertThat(saved.isCancelled()).isFalse();

        // No overflow, so no cancel operations
        verify(registrationRepository, never())
                .findByEventIdAndCanceledFalseOrderByRegisteredAtDesc(anyLong(), any());
        verify(registrationRepository, never()).saveAll(anyList());
    }

    // ---------- updateSnapshot (event not cancelled, with overflow) ----------

    @Test
    void updateSnapshot_ShouldCancelOverflowRegistrations_WhenCapacityReduced() {
        Long eventId = 1L;
        int capacity = 2;
        boolean cancelled = false;

        EventSnapshot existing = new EventSnapshot();
        existing.setEventId(eventId);
        existing.setCapacity(5);
        existing.setCancelled(false);
        when(snapshotRepository.findById(eventId)).thenReturn(Optional.of(existing));

        // 4 active registrations, capacity reduced to 2 => 2 must be cancelled
        when(registrationRepository.countByEventIdAndCanceledFalse(eventId)).thenReturn(4L);

        Registration r3 = new Registration();
        r3.setId(3L);
        Registration r4 = new Registration();
        r4.setId(4L);
        List<Registration> overflowList = List.of(r3, r4);
        Page<Registration> overflowPage = new PageImpl<>(overflowList);

        when(registrationRepository.findByEventIdAndCanceledFalseOrderByRegisteredAtDesc(
                eq(eventId), any(PageRequest.class)))
                .thenReturn(overflowPage);

        service.updateSnapshot(eventId, capacity, cancelled);

        // Snapshot saved with new capacity
        ArgumentCaptor<EventSnapshot> snapshotCaptor = ArgumentCaptor.forClass(EventSnapshot.class);
        verify(snapshotRepository, times(1)).save(snapshotCaptor.capture());
        EventSnapshot savedSnapshot = snapshotCaptor.getValue();
        assertThat(savedSnapshot.getCapacity()).isEqualTo(2);
        assertThat(savedSnapshot.isCancelled()).isFalse();

        // Overflow registrations should be marked cancelled and saved
        ArgumentCaptor<Iterable<Registration>> regCaptor =
                ArgumentCaptor.forClass(Iterable.class);
        verify(registrationRepository, times(1)).saveAll(regCaptor.capture());

        Iterable<Registration> iterable = regCaptor.getValue();
        List<Registration> savedRegs = (iterable instanceof List)
                ? (List<Registration>) iterable
                : org.assertj.core.util.Lists.newArrayList(iterable);

        assertThat(savedRegs).hasSize(2);
        assertThat(savedRegs.get(0).isCanceled()).isTrue();
        assertThat(savedRegs.get(1).isCanceled()).isTrue();
    }

    // ---------- updateSnapshot (event cancelled) ----------

    @Test
    void updateSnapshot_ShouldCancelAllRegistrations_WhenEventCancelled() {
        Long eventId = 2L;
        int capacity = 10;
        boolean cancelled = true;

        EventSnapshot existing = new EventSnapshot();
        existing.setEventId(eventId);
        existing.setCapacity(10);
        existing.setCancelled(false);
        when(snapshotRepository.findById(eventId)).thenReturn(Optional.of(existing));

        Registration r1 = new Registration();
        r1.setId(1L);
        r1.setCanceled(false);
        Registration r2 = new Registration();
        r2.setId(2L);
        r2.setCanceled(false);

        when(registrationRepository.findByEventIdAndCanceledFalse(eventId))
                .thenReturn(List.of(r1, r2));

        service.updateSnapshot(eventId, capacity, cancelled);

        // Snapshot saved as cancelled
        ArgumentCaptor<EventSnapshot> snapshotCaptor = ArgumentCaptor.forClass(EventSnapshot.class);
        verify(snapshotRepository).save(snapshotCaptor.capture());
        EventSnapshot savedSnapshot = snapshotCaptor.getValue();
        assertThat(savedSnapshot.isCancelled()).isTrue();

        // All active registrations should be cancelled
        ArgumentCaptor<List<Registration>> regCaptor = ArgumentCaptor.forClass(List.class);
        verify(registrationRepository).saveAll(regCaptor.capture());
        List<Registration> savedRegs = regCaptor.getValue();

        assertThat(savedRegs).hasSize(2);
        assertThat(savedRegs.get(0).isCanceled()).isTrue();
        assertThat(savedRegs.get(1).isCanceled()).isTrue();
    }

    @Test
    void updateSnapshot_WhenCancelledAndNoActiveRegistrations_ShouldNotCallSaveAll() {
        Long eventId = 3L;

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.empty());
        when(registrationRepository.findByEventIdAndCanceledFalse(eventId))
                .thenReturn(Collections.emptyList());

        service.updateSnapshot(eventId, 5, true);

        // Snapshot saved once
        verify(snapshotRepository, times(1)).save(any(EventSnapshot.class));
        // No registrations to save
        verify(registrationRepository, never()).saveAll(anyList());
    }

    // ---------- markCancelled ----------

    @Test
    void markCancelled_ShouldMarkSnapshotAndCancelAllRegistrations_WhenSnapshotExists() {
        Long eventId = 4L;

        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setCapacity(20);
        snapshot.setCancelled(false);
        when(snapshotRepository.findById(eventId)).thenReturn(Optional.of(snapshot));

        Registration r1 = new Registration();
        r1.setId(1L);
        r1.setCanceled(false);

        when(registrationRepository.findByEventIdAndCanceledFalse(eventId))
                .thenReturn(List.of(r1));

        service.markCancelled(eventId);

        ArgumentCaptor<EventSnapshot> snapshotCaptor = ArgumentCaptor.forClass(EventSnapshot.class);
        verify(snapshotRepository).save(snapshotCaptor.capture());
        EventSnapshot savedSnapshot = snapshotCaptor.getValue();
        assertThat(savedSnapshot.isCancelled()).isTrue();

        ArgumentCaptor<List<Registration>> regCaptor = ArgumentCaptor.forClass(List.class);
        verify(registrationRepository).saveAll(regCaptor.capture());
        List<Registration> savedRegs = regCaptor.getValue();
        assertThat(savedRegs).hasSize(1);
        assertThat(savedRegs.get(0).isCanceled()).isTrue();
    }

    @Test
    void markCancelled_ShouldDoNothing_WhenSnapshotDoesNotExist() {
        Long eventId = 5L;
        when(snapshotRepository.findById(eventId)).thenReturn(Optional.empty());

        service.markCancelled(eventId);

        verify(snapshotRepository, never()).save(any());
        verify(registrationRepository, never()).saveAll(anyList());
    }

    // ---------- get ----------

    @Test
    void get_ShouldReturnSnapshot_WhenExists() {
        Long eventId = 6L;
        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setCapacity(10);
        snapshot.setCancelled(false);

        when(snapshotRepository.findById(eventId)).thenReturn(Optional.of(snapshot));

        EventSnapshot result = service.get(eventId);

        assertThat(result).isNotNull();
        assertThat(result.getEventId()).isEqualTo(eventId);
        assertThat(result.getCapacity()).isEqualTo(10);
        assertThat(result.isCancelled()).isFalse();
    }

    @Test
    void get_ShouldReturnNull_WhenNotExists() {
        Long eventId = 7L;
        when(snapshotRepository.findById(eventId)).thenReturn(Optional.empty());

        EventSnapshot result = service.get(eventId);

        assertThat(result).isNull();
    }
}