package com.example.hotelreservation.model;

/**
 * Payment and settlement status for reservation billing.
 */
public enum PaymentStatus {
    PENDING,
    PARTIALLY_PAID,
    PAID,
    FAILED,
    REFUNDED
}
