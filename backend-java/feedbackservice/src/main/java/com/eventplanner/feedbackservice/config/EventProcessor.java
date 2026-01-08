package com.eventplanner.feedbackservice.config;

import com.eventplanner.common.EventCancelled;
import com.eventplanner.common.EventCreated;
import com.eventplanner.common.EventUpdated;
import com.eventplanner.feedbackservice.service.EventSnapshotService;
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
        snapshotService.addEvent(msg.getEventId(), msg.getEventDate(), false);
    }

    @KafkaListener(topics = "event-updated")
    public void onEventUpdated(EventUpdated msg) {
        snapshotService.addEvent(msg.getEventId(), msg.getEventDate(), false);
    }

    @KafkaListener(topics = "event-cancelled")
    public void onEventCancelled(EventCancelled msg) {
        snapshotService.markCancelled(msg.getEventId());
    }
}

