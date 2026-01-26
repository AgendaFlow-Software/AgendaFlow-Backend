package com.agenda_flow.user_service.dto;

import com.agenda_flow.user_service.domain.Role;
import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
        @NotBlank String name,
        @NotBlank Role role
) {}
