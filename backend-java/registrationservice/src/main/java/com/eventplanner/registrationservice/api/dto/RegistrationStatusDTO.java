package com.eventplanner.registrationservice.api.dto;

public record RegistrationStatusDTO(
        boolean registered,
        Long registrationId
) {}
