package com.eventplanner.feedbackservice.service;

import com.eventplanner.feedbackservice.api.dto.FeedbackDTO;
import com.eventplanner.feedbackservice.domain.EventSnapshot;
import com.eventplanner.feedbackservice.domain.Feedback;
import com.eventplanner.feedbackservice.exception.EventNotFoundException;
import com.eventplanner.feedbackservice.repository.FeedbackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private EventSnapshotService snapshotService;

    @InjectMocks
    private FeedbackService feedbackService;

    @Test
    void addFeedback_ShouldSaveAndReturnDTO_WhenEventExists() {
        Long eventId = 1L;
        String author = "John";
        String comment = "Great event!";

        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setEventDate(LocalDateTime.now().minusDays(1));
        snapshot.setCancelled(false);
        when(snapshotService.get(eventId)).thenReturn(snapshot);

        Feedback saved = new Feedback(eventId, author, comment);
        saved.setId(10L);
        when(feedbackRepository.save(any(Feedback.class))).thenReturn(saved);

        FeedbackDTO result = feedbackService.addFeedback(eventId, author, comment);

        ArgumentCaptor<Feedback> captor = ArgumentCaptor.forClass(Feedback.class);
        verify(feedbackRepository, times(1)).save(captor.capture());

        Feedback toSave = captor.getValue();
        assertThat(toSave.getEventId()).isEqualTo(eventId);
        assertThat(toSave.getAuthor()).isEqualTo(author);
        assertThat(toSave.getComment()).isEqualTo(comment);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getEventId()).isEqualTo(eventId);
        assertThat(result.getAuthor()).isEqualTo(author);
        assertThat(result.getComment()).isEqualTo(comment);
    }

    @Test
    void addFeedback_ShouldThrowEventNotFound_WhenSnapshotIsNull() {
        Long eventId = 2L;

        when(snapshotService.get(eventId)).thenReturn(null);

        assertThatThrownBy(() -> feedbackService.addFeedback(eventId, "John", "Nice"))
                .isInstanceOf(EventNotFoundException.class)
                .hasMessageContaining(String.valueOf(eventId));

        verify(feedbackRepository, never()).save(any());
    }

    @Test
    void getFeedbackForEvent_ShouldReturnMappedDTOs() {
        Long eventId = 3L;

        Feedback f1 = new Feedback(eventId, "Alice", "Good");
        f1.setId(1L);
        Feedback f2 = new Feedback(eventId, "Bob", "Awesome");
        f2.setId(2L);

        when(feedbackRepository.findByEventId(eventId)).thenReturn(List.of(f1, f2));

        List<FeedbackDTO> result = feedbackService.getFeedbackForEvent(eventId);

        assertThat(result).hasSize(2);

        FeedbackDTO dto1 = result.get(0);
        assertThat(dto1.getId()).isEqualTo(1L);
        assertThat(dto1.getEventId()).isEqualTo(eventId);
        assertThat(dto1.getAuthor()).isEqualTo("Alice");
        assertThat(dto1.getComment()).isEqualTo("Good");

        FeedbackDTO dto2 = result.get(1);
        assertThat(dto2.getId()).isEqualTo(2L);
        assertThat(dto2.getEventId()).isEqualTo(eventId);
        assertThat(dto2.getAuthor()).isEqualTo("Bob");
        assertThat(dto2.getComment()).isEqualTo("Awesome");
    }

    @Test
    void getFeedbackForEvent_ShouldReturnEmptyList_WhenNoFeedback() {
        Long eventId = 4L;

        when(feedbackRepository.findByEventId(eventId)).thenReturn(Collections.emptyList());

        List<FeedbackDTO> result = feedbackService.getFeedbackForEvent(eventId);

        assertThat(result).isEmpty();
    }

    @Test
    void addFeedback_ShouldThrowBadRequest_WhenEventIsCancelled() {
        Long eventId = 5L;
        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setEventDate(LocalDateTime.now().minusDays(1)); // Datum in verleden
        snapshot.setCancelled(true); // MAAR geannuleerd

        when(snapshotService.get(eventId)).thenReturn(snapshot);

        assertThatThrownBy(() -> feedbackService.addFeedback(eventId, "John", "Nice"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("geannuleerd");

        verify(feedbackRepository, never()).save(any());
    }

    @Test
    void addFeedback_ShouldThrowBadRequest_WhenEventIsInFuture() {
        Long eventId = 6L;
        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setEventDate(LocalDateTime.now().plusDays(1)); // Datum in de toekomst
        snapshot.setCancelled(false);

        when(snapshotService.get(eventId)).thenReturn(snapshot);

        assertThatThrownBy(() -> feedbackService.addFeedback(eventId, "John", "Too early"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pas mogelijk nadat het event heeft plaatsgevonden");

        verify(feedbackRepository, never()).save(any());
    }

    @Test
    void addFeedback_ShouldSucceed_WhenEventIsInPastAndNotCancelled() {
        Long eventId = 7L;
        EventSnapshot snapshot = new EventSnapshot();
        snapshot.setEventId(eventId);
        snapshot.setEventDate(LocalDateTime.now().minusHours(1)); // In het verleden
        snapshot.setCancelled(false);

        when(snapshotService.get(eventId)).thenReturn(snapshot);
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(i -> i.getArguments()[0]);

        assertThatCode(() -> feedbackService.addFeedback(eventId, "John", "Perfect timing"))
                .doesNotThrowAnyException();

        verify(feedbackRepository, times(1)).save(any());
    }
}