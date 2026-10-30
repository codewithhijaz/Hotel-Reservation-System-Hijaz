package com.example.hotelreservation.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Domain lifecycle status for a hotel reservation.
 *
 * Status Definitions:
 * - PENDING: Reservation request is placed and awaiting payment or staff confirmation.
 *   (Included for lifecycle completeness and future asynchronous payment workflows).
 * - CONFIRMED: Reservation is booked and confirmed; room inventory is locked for the stay interval.
 * - CHECKED_IN: Guest has arrived at the hotel and occupied the room. Room remains locked.
 * - CHECKED_OUT: Guest has vacated the room.
 * - COMPLETED: The stay, billing, and administrative records are finalized and closed.
 * - CANCELLED: Reservation was cancelled before arrival; room inventory is released.
 * - NO_SHOW: Guest failed to check in by the designated arrival window; room inventory is released.
 */
public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CHECKED_IN,
    CHECKED_OUT,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

    /**
     * Set of statuses that actively occupy or block room inventory.
     */
    public static final Set<ReservationStatus> BLOCKING_STATUSES = Collections.unmodifiableSet(
            EnumSet.of(PENDING, CONFIRMED, CHECKED_IN)
    );

    /**
     * Terminal statuses that permit no further state transitions.
     */
    public static final Set<ReservationStatus> TERMINAL_STATUSES = Collections.unmodifiableSet(
            EnumSet.of(CANCELLED, NO_SHOW, COMPLETED)
    );

    /**
     * Evaluates whether a transition from this status to target is permitted.
     *
     * Valid domain lifecycle transitions:
     * - PENDING -> CONFIRMED, CANCELLED
     * - CONFIRMED -> CHECKED_IN, CANCELLED, NO_SHOW
     * - CHECKED_IN -> CHECKED_OUT
     * - CHECKED_OUT -> COMPLETED
     * - CANCELLED -> no further transition (terminal)
     * - NO_SHOW -> no further transition (terminal)
     * - COMPLETED -> no further transition (terminal)
     */
    public boolean canTransitionTo(ReservationStatus target) {
        if (target == null || target == this) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == CONFIRMED || target == CANCELLED;
            case CONFIRMED -> target == CHECKED_IN || target == CANCELLED || target == NO_SHOW;
            case CHECKED_IN -> target == CHECKED_OUT;
            case CHECKED_OUT -> target == COMPLETED;
            case CANCELLED, NO_SHOW, COMPLETED -> false;
        };
    }

    public boolean isTerminal() {
        return TERMINAL_STATUSES.contains(this);
    }

    public boolean blocksInventory() {
        return BLOCKING_STATUSES.contains(this);
    }
}
