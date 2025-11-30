package com.eventplanner.registrationservice.config;

import com.eventplanner.eventservice.api.event.EventCancelled;
import com.eventplanner.eventservice.api.event.EventCreated;
import com.eventplanner.eventservice.api.event.EventUpdated;
import com.eventplanner.registrationservice.service.EventSnapshotService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EventProcessor {

    private final EventSnapshotService snapshotService;

    public EventProcessor(EventSnapshotService snapshotService) {
        this.snapshotService = snapshotService;
    }

    @KafkaListener(topics = "event-created")
    public void onEventCreated(EventCreated msg) {
        snapshotService.updateSnapshot(msg.getEventId(), msg.getCapacity(), false);
    }

    @KafkaListener(topics = "event-updated")
    public void onEventUpdated(EventUpdated msg) {
        snapshotService.updateSnapshot(msg.getEventId(), msg.getCapacity(), false);
    }

    @KafkaListener(topics = "event-cancelled")
    public void onEventCancelled(EventCancelled msg) {
        snapshotService.markCancelled(msg.getEventId());
    }
}

