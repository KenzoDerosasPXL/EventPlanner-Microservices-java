package com.eventplanner.registrationservice.api.dto;

import java.time.LocalDateTime;

public class RegistrationDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDateTime registeredAt;
    private String comment;
    private Long eventId;
    private boolean canceled = false;


    public RegistrationDTO() {}

    public RegistrationDTO(Long id, String firstName, String lastName, String email, LocalDateTime registeredAt, String comment, Long eventId, boolean canceled) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.registeredAt = registeredAt;
        this.comment = comment;
        this.eventId = eventId;
        this.canceled = canceled;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public boolean isCanceled() { return canceled; }
    public void setCanceled(boolean canceled) { this.canceled = canceled; }
}

