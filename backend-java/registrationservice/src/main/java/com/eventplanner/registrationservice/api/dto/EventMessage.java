package com.eventplanner.registrationservice.api.dto;

public class EventMessage {
    private Long eventId;
    private String type;

    public String getType() {
        return type;
    }

    public Object getEventId() {
        return eventId;
    }
}