package com.eventplanner.feedbackservice.api;

import com.eventplanner.feedbackservice.api.dto.FeedbackDTO;
import com.eventplanner.feedbackservice.api.request.FeedbackRequest;
import com.eventplanner.feedbackservice.service.FeedbackService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FeedbackController.class)
class FeedbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeedbackService feedbackService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void addFeedback_ShouldReturnCreatedFeedback() throws Exception {
        FeedbackRequest request = new FeedbackRequest();
        request.setEventId(1L);
        request.setAuthor("John");
        request.setComment("Nice event");

        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(10L);
        dto.setEventId(1L);
        dto.setAuthor("John");
        dto.setComment("Nice event");

        when(feedbackService.addFeedback(1L, "John", "Nice event")).thenReturn(dto);

        mockMvc.perform(post("/api/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.eventId").value(1L))
                .andExpect(jsonPath("$.author").value("John"))
                .andExpect(jsonPath("$.comment").value("Nice event"));

        verify(feedbackService, times(1))
                .addFeedback(1L, "John", "Nice event");
    }

    @Test
    void getFeedbackForEvent_ShouldReturnList() throws Exception {
        Long eventId = 2L;

        FeedbackDTO f1 = new FeedbackDTO();
        f1.setId(1L);
        f1.setEventId(eventId);
        f1.setAuthor("Alice");
        f1.setComment("Good");

        FeedbackDTO f2 = new FeedbackDTO();
        f2.setId(2L);
        f2.setEventId(eventId);
        f2.setAuthor("Bob");
        f2.setComment("Awesome");

        when(feedbackService.getFeedbackForEvent(eventId)).thenReturn(List.of(f1, f2));

        mockMvc.perform(get("/api/feedback/event/{eventId}", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].author").value("Alice"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].author").value("Bob"));

        verify(feedbackService, times(1)).getFeedbackForEvent(eventId);
    }
}