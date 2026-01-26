package com.agenda_flow.user_service.event;

import com.agenda_flow.user_service.domain.Role;

import java.util.UUID;

public record UserRegisteredEvent(
        UUID userId,
        String name,
        String email,
        Role role
) {}