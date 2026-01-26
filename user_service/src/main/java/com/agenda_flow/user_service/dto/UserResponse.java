package com.agenda_flow.user_service.dto;

import com.agenda_flow.user_service.domain.Role;

public record UserResponse(
        java.util.UUID id,
        String name,
        String email,
        Role role
) {}