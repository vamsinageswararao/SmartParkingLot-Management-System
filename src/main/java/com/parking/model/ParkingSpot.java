package com.parking.model;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Represents a single physical parking space.
 * Tracks its own availability using AtomicBoolean for thread safety —
 * so two vehicles entering at the same time cannot be assigned the same spot.
 */
public class ParkingSpot {

    private final String spotId;   // e.g. "F1-M-001"
    private final int floor;
    private final SpotSize size;
    private final AtomicBoolean occupied;

    public ParkingSpot(String spotId, int floor, SpotSize size) {
        this.spotId = spotId;
        this.floor = floor;
        this.size = size;
        this.occupied = new AtomicBoolean(false);
    }

    /**
     * Atomically tries to mark this spot as occupied.
     * Returns true if successful, false if already taken by another vehicle.
     */
    public boolean occupy() {
        return occupied.compareAndSet(false, true);
    }

    /** Frees the spot when a vehicle checks out. */
    public void vacate() {
        occupied.set(false);
    }

    public boolean  isAvailable()         { return !occupied.get(); }
    public boolean  canFit(VehicleType t) { return size.canFit(t); }

    public String   getSpotId() { return spotId; }
    public int      getFloor()  { return floor; }
    public SpotSize getSize()   { return size; }

    @Override
    public String toString() {
        return String.format("ParkingSpot[id=%-10s floor=%d  size=%-6s  status=%s]",
                spotId, floor, size, isAvailable() ? "FREE" : "OCCUPIED");
    }
}
