package com.eventplanner.feedbackservice.service;

import com.eventplanner.feedbackservice.api.dto.FeedbackDTO;
import com.eventplanner.feedbackservice.domain.Feedback;
import com.eventplanner.feedbackservice.exception.EventNotFoundException;
import com.eventplanner.feedbackservice.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    private final FeedbackRepository repository;
    private final EventSnapshotService snapshotService;

    public FeedbackService(FeedbackRepository repository, EventSnapshotService snapshotService) {
        this.repository = repository;
        this.snapshotService = snapshotService;
    }

    @Transactional
    public FeedbackDTO addFeedback(Long eventId, String author, String comment) {
        if (snapshotService.get(eventId) == null) {
            throw new EventNotFoundException(eventId);
        }
        Feedback feedback = new Feedback(eventId, author, comment);
        Feedback saved = repository.save(feedback);
        return mapToDTO(saved);
    }

    public List<FeedbackDTO> getFeedbackForEvent(Long eventId) {
        return repository.findByEventId(eventId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private FeedbackDTO mapToDTO(Feedback feedback) {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(feedback.getId());
        dto.setEventId(feedback.getEventId());
        dto.setAuthor(feedback.getAuthor());
        dto.setComment(feedback.getComment());
        return dto;
    }
}