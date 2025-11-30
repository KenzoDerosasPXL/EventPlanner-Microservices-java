package com.eventplanner.eventservice.service;

import com.eventplanner.eventservice.api.event.EventCancelled;
import com.eventplanner.eventservice.api.event.EventCreated;
import com.eventplanner.eventservice.api.event.EventUpdated;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishEventCreated(EventCreated event) {
        kafkaTemplate.send("event-created", event);
    }

    public void publishEventUpdated(EventUpdated event) {
        kafkaTemplate.send("event-updated", event);
    }

    public void publishEventCancelled(EventCancelled event) {
        kafkaTemplate.send("event-cancelled", event);
    }
}