package com.eventplanner.feedbackservice.service;

import com.eventplanner.feedbackservice.domain.EventSnapshot;
import com.eventplanner.feedbackservice.repository.EventSnapshotRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EventSnapshotService {

    private final EventSnapshotRepository repository;

    public EventSnapshotService(EventSnapshotRepository repository) {
        this.repository = repository;
    }

    public void addEvent(Long eventId, LocalDateTime eventDate, boolean cancelled) {
        EventSnapshot snapshot = repository.findById(eventId).orElse(new EventSnapshot());
        snapshot.setEventId(eventId);
        snapshot.setEventDate(eventDate);
        snapshot.setCancelled(cancelled);
        repository.save(snapshot);
    }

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
