package com.eventplanner.feedbackservice.service;

import com.eventplanner.feedbackservice.api.dto.FeedbackDTO;
import com.eventplanner.feedbackservice.domain.EventSnapshot;
import com.eventplanner.feedbackservice.domain.Feedback;
import com.eventplanner.feedbackservice.exception.EventNotFoundException;
import com.eventplanner.feedbackservice.repository.FeedbackRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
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
        EventSnapshot snapshot = snapshotService.get(eventId);

        if (snapshot == null) {
            throw new EventNotFoundException(eventId);
        }

        // Als het event geannuleerd is, mag er nooit feedback op gegeven worden
        if (snapshot.isCancelled()) {
            throw new IllegalArgumentException(
                    "Kan geen feedback geven: dit evenement is geannuleerd."
            );
        }

        // Check of de datum van het event al is verstreken
        if (LocalDateTime.now().isBefore(snapshot.getEventDate())) {
            throw new IllegalArgumentException(
                    "Feedback is pas mogelijk nadat het event heeft plaatsgevonden."
            );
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