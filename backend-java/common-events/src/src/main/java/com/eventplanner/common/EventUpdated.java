package com.eventplanner.common;

import lombok.Data;

@Data
public class EventUpdated {
    private Long eventId;
    private int capacity;

    public EventUpdated() {}

    public EventUpdated(Long id, int capacity) {
        this.eventId = id;
        this.capacity = capacity;
    }
}
