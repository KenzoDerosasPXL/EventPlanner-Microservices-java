package com.eventplanner.feedbackservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class EventSnapshot {

    @Id
    private Long eventId;
    private LocalDateTime eventDate;
    private boolean cancelled;
}