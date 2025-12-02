package com.eventplanner.feedbackservice.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long eventId;

    private String author;
    private String comment;

    public Feedback(Long eventId, String author, String comment) {
        this.eventId = eventId;
        this.author = author;
        this.comment = comment;
    }

    public Feedback() {

    }
}
