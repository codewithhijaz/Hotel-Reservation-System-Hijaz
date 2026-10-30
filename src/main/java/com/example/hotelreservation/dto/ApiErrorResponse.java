package com.example.hotelreservation.dto;

import java.time.Instant;

/**
 * Standardized, production-ready API error payload conforming to RFC 7807 principles.
 */
public record ApiErrorResponse(
        String timestamp,
        int status,
        String error,
        String message,
        String path
) {
    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(
                Instant.now().toString(),
                status,
                error,
                message != null ? message : "An error occurred.",
                path != null ? path : ""
        );
    }
}
