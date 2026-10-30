package com.example.hotelreservation.dto;

import com.example.hotelreservation.model.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull(message = "Role is required.")
        Role role
) {
}
