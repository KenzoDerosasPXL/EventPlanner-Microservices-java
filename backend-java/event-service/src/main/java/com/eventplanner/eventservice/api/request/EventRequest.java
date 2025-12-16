package com.eventplanner.eventservice.api.request;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class EventRequest {

    @NotEmpty(message = "Title is required")
    private String title;

    @NotBlank
    private String description;

    @Future
    private LocalDateTime date;

    @NotEmpty(message = "Location is required")
    private String location;

    @Min(1)
    private int capacity;

    @NotEmpty(message = "Organizer is required")
    private String organizer;

    public EventRequest() {

    }


    // Getters & setters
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
}
