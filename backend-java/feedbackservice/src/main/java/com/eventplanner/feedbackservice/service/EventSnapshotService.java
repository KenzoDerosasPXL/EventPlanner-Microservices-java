package com.eventplanner.feedbackservice.service;

import com.eventplanner.feedbackservice.domain.EventSnapshot;
import com.eventplanner.feedbackservice.repository.EventSnapshotRepository;
import org.springframework.stereotype.Service;

@Service
public class EventSnapshotService {

    private final EventSnapshotRepository repository;

    public EventSnapshotService(EventSnapshotRepository repository) {
        this.repository = repository;
    }

    public void addEvent(Long eventId) {
        repository.findById(eventId).orElseGet(() -> {
            EventSnapshot snapshot = new EventSnapshot();
            snapshot.setEventId(eventId);
            return repository.save(snapshot);
        });
    }

    public EventSnapshot get(Long eventId) {
        return repository.findById(eventId).orElse(null);
    }
}
