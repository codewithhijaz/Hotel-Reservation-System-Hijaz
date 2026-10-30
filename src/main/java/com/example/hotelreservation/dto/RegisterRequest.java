package com.example.hotelreservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Full name is required.")
        @Size(max = 100, message = "Full name cannot exceed 100 characters.")
        String fullName,

        @NotBlank(message = "Email address is required.")
        @Email(message = "Please provide a valid email address.")
        @Size(max = 150, message = "Email cannot exceed 150 characters.")
        String email,

        String username,

        @NotBlank(message = "Password is required.")
        @Size(min = 6, message = "Password must be at least 6 characters.")
        String password,

        String phone
) {
}
