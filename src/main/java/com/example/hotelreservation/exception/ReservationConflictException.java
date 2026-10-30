package com.example.hotelreservation.exception;

/**
 * Thrown when a reservation cannot be completed due to an inventory conflict,
 * such as an overlapping booking on the requested room.
 */
public class ReservationConflictException extends IllegalArgumentException {

    public ReservationConflictException(String message) {
        super(message);
    }

    public ReservationConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
