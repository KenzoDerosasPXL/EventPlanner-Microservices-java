package com.eventplanner.common;

import lombok.Data;

@Data
public class EventCreated {
    private Long eventId;
    private int capacity;

    public EventCreated() {}

    public EventCreated(Long id, int capacity) {
        this.eventId = id;
        this.capacity = capacity;
    }
}

