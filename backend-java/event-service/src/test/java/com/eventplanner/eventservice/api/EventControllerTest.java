package com.eventplanner.eventservice.api;

import com.eventplanner.eventservice.api.request.EventRequest;
import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.eventservice.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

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

    @MockBean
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

        mockMvc.perform(MockMvcRequestBuilders.post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isCreated());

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

        mockMvc.perform(MockMvcRequestBuilders.post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Title is required"));

        verify(eventService, never()).createEvent(any(EventRequest.class));
    }

    @Test
    void getAllEvents_ShouldReturnList() throws Exception {
        EventDTO events = new EventDTO();
        events.setId(1L);
        events.setTitle("E1");
        events.setDescription("Desc");
        events.setLocation("PXL");
        events.setCapacity(50);
        events.setOrganizer("Kenzo");
        events.setCancelled(false);

        List<EventDTO> eventsList = List.of(events);
        when(eventService.getAllEvents()).thenReturn(eventsList);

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

        verify(eventService, times(1)).getAllEvents();
    }

    @Test
    void getEventById_ShouldReturnEvent_WhenFound() throws Exception {
        Long id = 2L;
        EventDTO dto = new EventDTO();
        dto.setId(id);
        dto.setTitle("Event");
        dto.setDescription("Desc");
        dto.setLocation("PXL");
        dto.setCapacity(30);
        dto.setOrganizer("Org");
        dto.setCancelled(false);

        when(eventService.getEventById(id)).thenReturn(dto);

        mockMvc.perform(get("/api/events/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.title").value("Event"));

        verify(eventService, times(1)).getEventById(id);
    }

    @Test
    void updateEvent_ShouldReturnUpdatedEvent() throws Exception {
        Long id = 3L;
        LocalDateTime futureDate = LocalDateTime.now().plusDays(5);

        EventRequest request = new EventRequest();
        request.setTitle("Updated");
        request.setDescription("NewDesc");
        request.setDate(futureDate);
        request.setLocation("NewLoc");
        request.setCapacity(80);
        request.setOrganizer("NewOrg");

        EventDTO updatedDto = new EventDTO();
        updatedDto.setId(id);
        updatedDto.setTitle("Updated");
        updatedDto.setDescription("NewDesc");
        updatedDto.setLocation("NewLoc");
        updatedDto.setCapacity(80);
        updatedDto.setOrganizer("NewOrg");
        updatedDto.setCancelled(false);

        when(eventService.updateEvent(eq(id), any(EventRequest.class))).thenReturn(updatedDto);

        mockMvc.perform(put("/api/events/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3L))
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.capacity").value(80));

        verify(eventService, times(1)).updateEvent(eq(id), any(EventRequest.class));
    }

    @Test
    void cancelEvent_ShouldReturnNoContent() throws Exception {
        Long id = 1L;
        EventDTO dto = new EventDTO();
        dto.setId(id);
        dto.setCancelled(true);
        when(eventService.cancelEvent(id)).thenReturn(dto);

        mockMvc.perform(patch("/api/events/{id}/cancel", id))
                .andExpect(status().isNoContent()); // 204 No Content

        verify(eventService, times(1)).cancelEvent(id);
    }
}