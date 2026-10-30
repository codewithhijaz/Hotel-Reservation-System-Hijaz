package com.example.hotelreservation.model;

/**
 * Status of a physical room in the hotel.
 * Governs housekeeping, maintenance, occupancy, and check-in readiness.
 */
public enum RoomStatus {
    AVAILABLE,
    RESERVED,
    OCCUPIED,
    DIRTY,
    CLEANING,
    INSPECTION,
    MAINTENANCE,
    OUT_OF_ORDER;

    /**
     * Determines whether this room status can legally transition to the target status.
     */
    public boolean canTransitionTo(RoomStatus target) {
        if (target == null || this == target) {
            return false;
        }
        return switch (this) {
            case AVAILABLE -> target == RESERVED
                    || target == OCCUPIED
                    || target == DIRTY
                    || target == CLEANING
                    || target == MAINTENANCE
                    || target == OUT_OF_ORDER;

            case RESERVED -> target == OCCUPIED
                    || target == AVAILABLE
                    || target == DIRTY
                    || target == MAINTENANCE
                    || target == OUT_OF_ORDER;

            case OCCUPIED -> target == DIRTY
                    || target == MAINTENANCE
                    || target == OUT_OF_ORDER;

            case DIRTY -> target == CLEANING
                    || target == INSPECTION
                    || target == AVAILABLE
                    || target == MAINTENANCE
                    || target == OUT_OF_ORDER;

            case CLEANING -> target == INSPECTION
                    || target == AVAILABLE
                    || target == DIRTY
                    || target == MAINTENANCE
                    || target == OUT_OF_ORDER;

            case INSPECTION -> target == AVAILABLE
                    || target == DIRTY
                    || target == CLEANING
                    || target == MAINTENANCE
                    || target == OUT_OF_ORDER;

            case MAINTENANCE -> target == DIRTY
                    || target == CLEANING
                    || target == INSPECTION
                    || target == AVAILABLE
                    || target == OUT_OF_ORDER;

            case OUT_OF_ORDER -> target == MAINTENANCE
                    || target == DIRTY
                    || target == CLEANING
                    || target == INSPECTION
                    || target == AVAILABLE;
        };
    }

    /**
     * Returns true if the room is clean, prepared, and ready for guest check-in.
     */
    public boolean isReadyForCheckIn() {
        return this == AVAILABLE || this == RESERVED;
    }

    /**
     * Returns true if the room is operational for booking and catalogue search.
     */
    public boolean isAvailableForBooking() {
        return this != MAINTENANCE && this != OUT_OF_ORDER;
    }
}
