package com.example.hotelreservation.dto;

public record UserSummaryResponse(
        Long id,
        String username,
        String email,
        String role
) {
}
