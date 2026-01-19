package com.agenda_flow.auth_service.dto;

public record TokenValidationResponse(
        boolean valid,
        String email,
        String role
) {}