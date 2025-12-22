package com.eventplanner.feedbackservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class EventSnapshot {

    @Id
    private Long eventId;

}