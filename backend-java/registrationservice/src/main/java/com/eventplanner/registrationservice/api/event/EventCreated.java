package com.eventplanner.registrationservice.api.event;

import lombok.Data;

@Data
public class EventCreated {
    private Long eventId;
    private int capacity;

    public EventCreated(Long id, int capacity) {
        this.eventId = id;
        this.capacity = capacity;
    }
}

