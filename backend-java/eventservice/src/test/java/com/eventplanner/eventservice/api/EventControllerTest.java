package com.eventplanner.eventservice.api;

import com.eventplanner.eventservice.api.request.EventRequest;
import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.eventservice.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createEvent_ShouldReturnCreated_WhenValidRequest() throws Exception {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1);

        EventRequest request = new EventRequest();
        request.setTitle("Title");
        request.setDescription("Desc");
        request.setDate(futureDate);
        request.setLocation("PXL");
        request.setCapacity(50);
        request.setOrganizer("Kenzo");

        // Perform POST request
        mockMvc.perform(MockMvcRequestBuilders.post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isCreated());

        // Verify service was called once
        verify(eventService, times(1)).createEvent(any(EventRequest.class));
    }

    @Test
    void createEvent_ShouldReturnBadRequest_WhenTitleIsEmpty() throws Exception {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1);

        EventRequest request = new EventRequest();
        request.setTitle("");
        request.setDescription("Desc");
        request.setDate(futureDate);
        request.setLocation("PXL");
        request.setCapacity(50);
        request.setOrganizer("Kenzo");

        // Perform POST requesty
        mockMvc.perform(MockMvcRequestBuilders.post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Title is required"));

        // Verify service was called once
        verify(eventService, never()).createEvent(any(EventRequest.class));
    }


    @Test
    void getAllEvents_ShouldReturnList() throws Exception {
        // Prepare real DTOs to return
        EventDTO events = new EventDTO();

        events.setId(1L);
        events.setTitle("E1");
        events.setDescription("Desc");
        events.setLocation("PXL");
        events.setCapacity(50);
        events.setOrganizer("Kenzo");
        events.setCancelled(false);

        List<EventDTO> eventsList = List.of(events);

        // Make the mock return these DTOs
        when(eventService.getAllEvents()).thenReturn(eventsList);

        // Perform the request
        mockMvc.perform(get("/api/events")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("E1"))
                .andExpect(jsonPath("$[0].description").value("Desc"))
                .andExpect(jsonPath("$[0].location").value("PXL"))
                .andExpect(jsonPath("$[0].capacity").value(50))
                .andExpect(jsonPath("$[0].organizer").value("Kenzo"))
                .andExpect(jsonPath("$[0].cancelled").value(false));

        // Verify the service was called
        verify(eventService, times(1)).getAllEvents();
    }

    @Test
    void cancelEvent_ShouldReturnNoContent() throws Exception {
        // no need to mock return value since the method is void
        doNothing().when(eventService).cancelEvent(1L);

        mockMvc.perform(patch("/api/events/1/cancel"))
                .andExpect(status().isNoContent()); // 204 No Content

        verify(eventService, times(1)).cancelEvent(1L);
    }

}
