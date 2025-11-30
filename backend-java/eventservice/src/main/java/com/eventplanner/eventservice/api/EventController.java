package com.eventplanner.eventservice.api;

import com.eventplanner.eventservice.api.dto.EventDTO;
import com.eventplanner.eventservice.api.request.EventRequest;
import com.eventplanner.eventservice.domain.Event;
import com.eventplanner.eventservice.service.EventService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private static final Logger logger = LoggerFactory.getLogger(EventController.class);

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@Valid @RequestBody EventRequest request) {
        logger.info("Creating new event: {}", request.getTitle());
        EventDTO dto = service.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping
    public ResponseEntity<List<EventDTO>> getAllEvents() {
        return ResponseEntity.ok(service.getAllEvents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
        logger.info("Fetching event with id {}", id);
        return ResponseEntity.ok(service.getEventById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable Long id,
                                                @Valid @RequestBody EventRequest request) {
        return ResponseEntity.ok(service.updateEvent(id, request));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventDTO> cancelEvent(@PathVariable Long id) {
        service.cancelEvent(id);
        return ResponseEntity.noContent().build();
    }
}