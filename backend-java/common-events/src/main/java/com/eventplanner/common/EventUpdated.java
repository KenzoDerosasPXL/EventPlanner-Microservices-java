package com.eventplanner.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventUpdated {
    private Long eventId;
    private int capacity;
    private LocalDateTime eventDate;

    public EventUpdated() {}

    public EventUpdated(Long id, int capacity, LocalDateTime eventDate) {
        this.eventId = id;
        this.capacity = capacity;
        this.eventDate = eventDate;
    }
}
