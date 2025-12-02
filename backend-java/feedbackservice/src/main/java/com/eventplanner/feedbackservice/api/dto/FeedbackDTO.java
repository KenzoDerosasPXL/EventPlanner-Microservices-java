package com.eventplanner.feedbackservice.api.dto;

import lombok.Data;

@Data
public class FeedbackDTO {
    private Long id;
    private Long eventId;
    private String author;
    private String comment;
}
