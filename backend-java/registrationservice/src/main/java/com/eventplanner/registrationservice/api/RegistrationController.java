package com.eventplanner.registrationservice.api;

import com.eventplanner.registrationservice.api.dto.RegistrationDTO;
import com.eventplanner.registrationservice.api.dto.RegistrationStatusDTO;
import com.eventplanner.registrationservice.api.request.RegistrationRequest;
import com.eventplanner.registrationservice.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService service;

    public RegistrationController(RegistrationService service) {
        this.service = service;
    }

    //US4
    @PostMapping
    public ResponseEntity<RegistrationDTO> createRegistration(@Valid @RequestBody RegistrationRequest request) {
        RegistrationDTO dto = service.createRegistration(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    //Not required
    @GetMapping
    public ResponseEntity<List<RegistrationDTO>> getAllRegistrations() {
        List<RegistrationDTO> registrations = service.getAllRegistrations();
        return ResponseEntity.ok(registrations);
    }

    //Not required
    @GetMapping("/{id}")
    public ResponseEntity<RegistrationDTO> getRegistrationById(@PathVariable Long id) {
        RegistrationDTO dto = service.getRegistrationById(id);
        return ResponseEntity.ok(dto);
    }

    //Not required
    @PutMapping("/{id}")
    public ResponseEntity<RegistrationDTO> updateRegistration(
            @PathVariable Long id, @Valid @RequestBody RegistrationRequest request) {
        RegistrationDTO dto = service.updateRegistration(id, request);
        return ResponseEntity.ok(dto);
    }

    //US5
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelRegistration(@PathVariable Long id) {
        service.cancelRegistration(id);
        return ResponseEntity.noContent().build();
    }

    //US6
    @GetMapping("/events/{id}/available-seats")
    public ResponseEntity<Integer> getAvailableSeats(@PathVariable Long id) {
        int seats = service.getAvailableSeats(id);
        return ResponseEntity.ok(seats);
    }

    @GetMapping("/events/{eventId}/registration-status")
    public ResponseEntity<RegistrationStatusDTO> getRegistrationStatus(
            @PathVariable Long eventId,
            @RequestParam String email) {

        return ResponseEntity.ok(
                service.getRegistrationStatus(eventId, email)
        );
    }
}