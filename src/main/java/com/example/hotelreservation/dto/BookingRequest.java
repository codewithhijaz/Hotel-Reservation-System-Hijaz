package com.example.hotelreservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BookingRequest(
        @NotBlank(message = "Customer name is required.")
        @Size(max = 100, message = "Customer name cannot exceed 100 characters.")
        String name,

        @NotBlank(message = "Phone number is required.")
        @Size(max = 25, message = "Phone number cannot exceed 25 characters.")
        String phone,

        @NotBlank(message = "Email address is required.")
        @Email(message = "Please provide a valid email address.")
        @Size(max = 150, message = "Email address cannot exceed 150 characters.")
        String email,

        @NotNull(message = "Room number is required.")
        @Positive(message = "Room number must be positive.")
        Integer roomNumber,

        @NotNull(message = "Check-in date is required.")
        @FutureOrPresent(message = "Check-in date cannot be in the past.")
        LocalDate checkIn,

        @NotNull(message = "Check-out date is required.")
        LocalDate checkOut,

        @NotNull(message = "Guest count is required.")
        @Min(value = 1, message = "Guest count must be at least 1.")
        Integer guests
) {
}
