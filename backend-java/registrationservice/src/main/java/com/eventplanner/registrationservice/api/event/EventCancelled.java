package com.eventplanner.registrationservice.api.event;

import lombok.Data;

@Data
public class EventCancelled {
    private Long eventId;

    public EventCancelled(Long id) {
        this.eventId = id;
    }
}
