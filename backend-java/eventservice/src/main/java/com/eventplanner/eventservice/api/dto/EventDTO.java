package com.eventplanner.eventservice.api.dto;

import java.time.LocalDateTime;

public class EventDTO {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime date;
    private String location;
    private int capacity;
    private String organizer;
    private boolean cancelled;

    public EventDTO() {

    }

    public EventDTO(long l, String t, String d, LocalDateTime now, String l1, int i, String o, boolean b) {
    }

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }

    public boolean isCancelled() { return cancelled; }
    public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
}
