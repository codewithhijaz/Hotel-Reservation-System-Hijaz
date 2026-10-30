package com.example.hotelreservation.model;

/**
 * Enumeration of auditable business and administrative action types.
 */
public enum AuditActionType {
    // Reservation lifecycle
    RESERVATION_CREATED,
    RESERVATION_CONFIRMED,
    RESERVATION_CANCELLED,
    RESERVATION_CHECKED_IN,
    RESERVATION_CHECKED_OUT,
    RESERVATION_COMPLETED,
    RESERVATION_MARKED_NO_SHOW,

    // Room operations & housekeeping
    ROOM_CREATED,
    ROOM_UPDATED,
    ROOM_DELETED,
    ROOM_STATUS_CHANGED,
    ROOM_CLEANING_STARTED,
    ROOM_CLEANING_COMPLETED,
    ROOM_INSPECTED,
    ROOM_MARKED_AVAILABLE,
    ROOM_SENT_TO_MAINTENANCE,

    // Billing & financial operations
    PAYMENT_RECORDED,
    PAYMENT_UPDATED,
    REFUND_RECORDED,

    // User management & authentication
    USER_CREATED,
    USER_DISABLED,
    USER_ENABLED,
    USER_ROLE_CHANGED,
    USER_PASSWORD_RESET,
    LOGIN_SUCCESS,
    LOGIN_FAILURE,
    LOGOUT
}
