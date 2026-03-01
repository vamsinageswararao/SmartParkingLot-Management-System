package com.parking.model;

/**
 * Physical size category of a parking spot.
 *
 * Compatibility rule:
 *   SMALL  → fits MOTORCYCLE only
 *   MEDIUM → fits CAR and MOTORCYCLE
 *   LARGE  → fits BUS, CAR, and MOTORCYCLE
 */
public enum SpotSize {

    SMALL (1),
    MEDIUM(2),
    LARGE (3);

    private final int maxSizeRank;

    SpotSize(int maxSizeRank) {
        this.maxSizeRank = maxSizeRank;
    }

    /** Returns true if this spot is large enough for the given vehicle type. */
    public boolean canFit(VehicleType vehicleType) {
        return vehicleType.getSizeRank() <= this.maxSizeRank;
    }
}
