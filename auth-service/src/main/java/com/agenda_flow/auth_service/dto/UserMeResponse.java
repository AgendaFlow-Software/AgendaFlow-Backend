package com.agenda_flow.auth_service.dto;

public record UserMeResponse(
        String email,
        String role
) {}
