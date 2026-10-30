package com.example.hotelreservation.model;

/**
 * Types of business and operational notification events in the hotel reservation system.
 */
public enum NotificationType {
    BOOKING_CREATED,
    BOOKING_CONFIRMED,
    BOOKING_CANCELLED,
    CHECK_IN_COMPLETED,
    CHECK_OUT_COMPLETED,
    PAYMENT_RECEIVED,
    REFUND_RECORDED,
    NO_SHOW_RECORDED,
    ROOM_READY
}
