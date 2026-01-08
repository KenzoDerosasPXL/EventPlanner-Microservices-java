package com.eventplanner.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventCreated {
    private Long eventId;
    private int capacity;
    private LocalDateTime eventDate;

    public EventCreated() {}

    public EventCreated(Long id, int capacity, LocalDateTime eventDate) {
        this.eventId = id;
        this.capacity = capacity;
        this.eventDate = eventDate;
    }
}

