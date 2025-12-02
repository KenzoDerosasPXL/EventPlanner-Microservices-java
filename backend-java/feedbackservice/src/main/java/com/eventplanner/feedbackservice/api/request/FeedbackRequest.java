package com.eventplanner.feedbackservice.api.request;

import lombok.Data;

@Data
public class FeedbackRequest {
    private Long eventId;
    private String author;
    private String comment;
}
