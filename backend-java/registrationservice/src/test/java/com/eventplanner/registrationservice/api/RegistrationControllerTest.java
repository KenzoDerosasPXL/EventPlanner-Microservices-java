package com.eventplanner.registrationservice.api;

import com.eventplanner.registrationservice.api.dto.RegistrationDTO;
import com.eventplanner.registrationservice.api.dto.RegistrationStatusDTO;
import com.eventplanner.registrationservice.api.request.RegistrationRequest;
import com.eventplanner.registrationservice.service.RegistrationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RegistrationController.class)
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegistrationService registrationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createRegistration_ShouldReturnCreated() throws Exception {
        RegistrationRequest request = new RegistrationRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");
        request.setEventId(1L);

        RegistrationDTO dto = new RegistrationDTO(
                10L, "John", "Doe", "john@example.com",
                LocalDateTime.now(), 1L, false
        );
        when(registrationService.createRegistration(any(RegistrationRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/api/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        verify(registrationService, times(1)).createRegistration(any(RegistrationRequest.class));
    }

    @Test
    void getAllRegistrations_ShouldReturnList() throws Exception {
        RegistrationDTO dto = new RegistrationDTO(
                1L, "A", "B", "a@example.com",
                LocalDateTime.now(), 2L, false
        );
        when(registrationService.getAllRegistrations()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/registrations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1L));

        verify(registrationService, times(1)).getAllRegistrations();
    }

    @Test
    void getRegistrationById_ShouldReturnDto() throws Exception {
        RegistrationDTO dto = new RegistrationDTO(
                5L, "John", "Doe", "john@example.com",
                LocalDateTime.now(), 3L, false
        );
        when(registrationService.getRegistrationById(5L)).thenReturn(dto);

        mockMvc.perform(get("/api/registrations/{id}", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5L));

        verify(registrationService, times(1)).getRegistrationById(5L);
    }

    @Test
    void updateRegistration_ShouldReturnUpdatedDto() throws Exception {
        Long id = 7L;
        RegistrationRequest req = new RegistrationRequest();
        req.setFirstName("New");
        req.setLastName("Name");
        req.setEmail("new@example.com");

        RegistrationDTO dto = new RegistrationDTO(
                id, "New", "Name", "new@example.com",
                LocalDateTime.now(), 3L, false
        );
        when(registrationService.updateRegistration(eq(id), any(RegistrationRequest.class))).thenReturn(dto);

        mockMvc.perform(put("/api/registrations/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("New"))
                .andExpect(jsonPath("$.email").value("new@example.com"));

        verify(registrationService, times(1))
                .updateRegistration(eq(id), any(RegistrationRequest.class));
    }

    @Test
    void cancelRegistration_ShouldReturnNoContent() throws Exception {
        doNothing().when(registrationService).cancelRegistration(1L);

        mockMvc.perform(patch("/api/registrations/{id}/cancel", 1L))
                .andExpect(status().isNoContent());

        verify(registrationService, times(1)).cancelRegistration(1L);
    }

    @Test
    void getAvailableSeats_ShouldReturnSeats() throws Exception {
        when(registrationService.getAvailableSeats(2L)).thenReturn(5);

        mockMvc.perform(get("/api/registrations/events/{id}/available-seats", 2L))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));

        verify(registrationService, times(1)).getAvailableSeats(2L);
    }

    @Test
    void getRegistrationStatus_ShouldReturnStatus() throws Exception {
        RegistrationStatusDTO status = new RegistrationStatusDTO(true, 11L);
        when(registrationService.getRegistrationStatus(3L, "user@example.com")).thenReturn(status);

        mockMvc.perform(get("/api/registrations/events/{eventId}/registration-status", 3L)
                        .param("email", "user@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registered").value(true))
                .andExpect(jsonPath("$.registrationId").value(11L));

        verify(registrationService, times(1))
                .getRegistrationStatus(3L, "user@example.com");
    }
}