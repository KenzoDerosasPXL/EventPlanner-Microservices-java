package com.eventplanner.registrationservice.config;

import com.eventplanner.registrationservice.api.dto.EventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EventProcessor {

    private static final Logger logger = LoggerFactory.getLogger(EventProcessor.class);

    // Simulate a listener method
    public void handleEvent(EventMessage eventMessage) {
        logger.info("Received event: {}", eventMessage);

        switch (eventMessage.getType()) {
            case "EVENT_CANCELLED":
                // TODO: cancel registrations for this event
                logger.warn("Event {} cancelled, handle registrations", eventMessage.getEventId());
                break;
            case "EVENT_CAPACITY_UPDATED":
                // TODO: check if registrations exceed capacity
                logger.info("Event {} capacity updated", eventMessage.getEventId());
                break;
        }
    }
}
