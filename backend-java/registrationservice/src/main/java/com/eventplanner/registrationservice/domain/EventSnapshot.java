package com.eventplanner.registrationservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class EventSnapshot {

    @Id
    private Long eventId;

    private int capacity;
    private boolean cancelled;
}