package com.eventplanner.registrationservice.service;

import com.eventplanner.registrationservice.domain.EventSnapshot;
import com.eventplanner.registrationservice.repository.EventSnapshotRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class EventSnapshotService {

    private final EventSnapshotRepository repository;

    public EventSnapshotService(EventSnapshotRepository repository) {
        this.repository = repository;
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
    }

    @Transactional
    public void markCancelled(Long eventId) {
        repository.findById(eventId).ifPresent(snapshot -> {
            snapshot.setCancelled(true);
            repository.save(snapshot);
        });
    }

    public EventSnapshot get(Long eventId) {
        return repository.findById(eventId).orElse(null);
    }
}
