package com.eventplanner.feedbackservice.api;

import com.eventplanner.feedbackservice.api.dto.FeedbackDTO;
import com.eventplanner.feedbackservice.api.request.FeedbackRequest;
import com.eventplanner.feedbackservice.service.FeedbackService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService service;

    public FeedbackController(FeedbackService service) {
        this.service = service;
    }

    // US7: Add feedback
    @PostMapping
    public FeedbackDTO addFeedback(@RequestBody FeedbackRequest request) {
        return service.addFeedback(request.getEventId(), request.getAuthor(), request.getComment());
    }

    // US8: Get feedback for a specific event
    @GetMapping("/event/{eventId}")
    public List<FeedbackDTO> getFeedbackForEvent(@PathVariable Long eventId) {
        return service.getFeedbackForEvent(eventId);
    }
}
