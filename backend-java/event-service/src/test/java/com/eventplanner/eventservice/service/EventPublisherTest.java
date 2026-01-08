package com.eventplanner.eventservice.service;

import com.eventplanner.common.EventCancelled;
import com.eventplanner.common.EventCreated;
import com.eventplanner.common.EventUpdated;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventPublisherTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private EventPublisher eventPublisher;

    @Test
    void publishEventCreated_ShouldSendToCorrectTopic() {
        // Voeg een datum toe als derde argument
        EventCreated event = new EventCreated(1L, 50, LocalDateTime.now().plusDays(1));

        eventPublisher.publishEventCreated(event);

        verify(kafkaTemplate, times(1))
                .send(eq("event-created"), same(event));
    }

    @Test
    void publishEventUpdated_ShouldSendToCorrectTopic() {
        // Voeg een datum toe als derde argument
        EventUpdated event = new EventUpdated(2L, 100, LocalDateTime.now().plusDays(2));

        eventPublisher.publishEventUpdated(event);

        verify(kafkaTemplate, times(1))
                .send(eq("event-updated"), same(event));
    }

    @Test
    void publishEventCancelled_ShouldSendToCorrectTopic() {
        EventCancelled event = new EventCancelled(3L);

        eventPublisher.publishEventCancelled(event);

        verify(kafkaTemplate, times(1))
                .send(eq("event-cancelled"), same(event));
    }
}