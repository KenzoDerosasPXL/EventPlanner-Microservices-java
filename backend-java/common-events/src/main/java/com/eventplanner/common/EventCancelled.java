package com.eventplanner.common;

import lombok.Data;

@Data
public class EventCancelled {
    private Long eventId;
    private boolean cancelled;

    public EventCancelled() {}

    public EventCancelled(Long id) {
        this.eventId = id;
    }
}
