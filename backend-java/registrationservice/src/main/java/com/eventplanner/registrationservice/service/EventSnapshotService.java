package com.eventplanner.registrationservice.service;

import com.eventplanner.registrationservice.domain.EventSnapshot;
import com.eventplanner.registrationservice.domain.Registration;
import com.eventplanner.registrationservice.repository.EventSnapshotRepository;
import com.eventplanner.registrationservice.repository.RegistrationRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventSnapshotService {

    private final EventSnapshotRepository repository;
    private final RegistrationRepository registrationRepository;

    public EventSnapshotService(EventSnapshotRepository repository,
                                RegistrationRepository registrationRepository) {
        this.repository = repository;
        this.registrationRepository = registrationRepository;
    }


    @Transactional
    public void updateSnapshot(Long eventId, int capacity, boolean cancelled) {
        EventSnapshot snapshot = repository.findById(eventId)
                .orElseGet(() -> {
                    EventSnapshot e = new EventSnapshot();
                    e.setEventId(eventId);
                    return e;
                });

        snapshot.setCapacity(capacity);
        snapshot.setCancelled(cancelled);
        repository.save(snapshot);

        if (cancelled) {
            // Event cancelled: cancel all registrations for this event
            cancelAllRegistrationsForEvent(eventId);
        } else {
            // Event still active: just enforce new capacity
            enforceCapacityLimit(eventId, capacity);
        }
    }

    private void enforceCapacityLimit(Long eventId, int newCapacity) {
        long activeCount = registrationRepository.countByEventIdAndCanceledFalse(eventId);

        if (activeCount <= newCapacity) {
            return; // Nothing to do, current registrations fit within the new capacity
        }

        int toCancel = (int) (activeCount - newCapacity);

        // Fetch the last (most recently created) registrations over the new limit
        PageRequest pageRequest = PageRequest.of(0, toCancel);
        Page<Registration> overflowRegistrations =
                registrationRepository.findByEventIdAndCanceledFalseOrderByRegisteredAtDesc(eventId, pageRequest);

        overflowRegistrations.forEach(reg -> reg.setCanceled(true));
        registrationRepository.saveAll(overflowRegistrations);
    }

    private void cancelAllRegistrationsForEvent(Long eventId) {
        List<Registration> activeRegistrations =
                registrationRepository.findByEventIdAndCanceledFalse(eventId);

        if (activeRegistrations.isEmpty()) {
            return;
        }

        activeRegistrations.forEach(reg -> reg.setCanceled(true));
        registrationRepository.saveAll(activeRegistrations);
    }

    @Transactional
    public void markCancelled(Long eventId) {
        repository.findById(eventId).ifPresent(snapshot -> {
            snapshot.setCancelled(true);
            repository.save(snapshot);

            // IMPORTANT: also cancel all registrations
            cancelAllRegistrationsForEvent(eventId);
        });
    }

    public EventSnapshot get(Long eventId) {
        return repository.findById(eventId).orElse(null);
    }
}
