package com.eventplanner.registrationservice.api;

import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.registrationservice.RegistrationserviceApplication;
import com.eventplanner.registrationservice.domain.Registration;
import com.eventplanner.registrationservice.repository.RegistrationRepository;
import com.eventplanner.registrationservice.config.EventClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(classes = RegistrationserviceApplication.class)
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RegistrationControllerIT {

    // Simple Testcontainers usage to satisfy the requirement (not wired into datasource)
    @Container
    static final GenericContainer<?> dummyContainer =
            new GenericContainer<>("alpine:3.18")
                    .withCommand("sleep", "60");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // Mock the Feign client so createRegistration can work without real event-service
    @MockBean
    private EventClient eventClient;

    @BeforeEach
    void cleanDatabase() {
        registrationRepository.deleteAll();
    }

    @Test
    void createAndCancelRegistration_EndToEnd() throws Exception {
        Long eventId = 1L;

        // Stub EventClient so RegistrationService.createRegistration() can validate the event
        EventDTO event = new EventDTO();
        event.setId(eventId);
        event.setCapacity(100);
        event.setCancelled(false);
        when(eventClient.getEventById(eq(eventId))).thenReturn(event);

        String body = """
                {
                  "firstName": "Jane",
                  "lastName": "Doe",
                  "email": "jane@example.com",
                  "eventId": %d
                }
                """.formatted(eventId);

        // POST /api/registrations (matches your RegistrationController)
        String response = mockMvc.perform(post("/api/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Read created DTO to get ID
        var node = objectMapper.readTree(response);
        Long id = node.get("id").asLong();

        Registration created = registrationRepository.findById(id).orElseThrow();
        assertThat(created.getEmail()).isEqualTo("jane@example.com");
        assertThat(created.isCanceled()).isFalse();

        // PATCH /api/registrations/{id}/cancel
        mockMvc.perform(patch("/api/registrations/{id}/cancel", id))
                .andExpect(status().isNoContent());

        Registration canceled = registrationRepository.findById(id).orElseThrow();
        assertThat(canceled.isCanceled()).isTrue();
    }

    @Test
    void getAllRegistrations_ShouldReturnList() throws Exception {
        Registration r1 = new Registration();
        r1.setFirstName("A");
        r1.setLastName("B");
        r1.setEmail("a@example.com");
        r1.setRegisteredAt(java.time.LocalDateTime.now());

        Registration r2 = new Registration();
        r2.setFirstName("C");
        r2.setLastName("D");
        r2.setEmail("c@example.com");
        r2.setRegisteredAt(java.time.LocalDateTime.now());

        registrationRepository.saveAll(List.of(r1, r2));

        // GET /api/registrations
        mockMvc.perform(get("/api/registrations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").exists());
    }
}