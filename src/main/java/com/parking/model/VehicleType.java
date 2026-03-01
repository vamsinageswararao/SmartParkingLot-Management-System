package com.parking.model;

/**
 * Defines vehicle categories supported by the parking lot.
 * Each type carries a size rank (used for spot matching)
 * and an hourly rate.
 */
public enum VehicleType {

    MOTORCYCLE(1, 20.0),   // ₹20 / hour
    CAR       (2, 50.0),   // ₹50 / hour
    BUS       (3, 100.0);  // ₹100 / hour

    private final int    sizeRank;
    private final double hourlyRate;

    VehicleType(int sizeRank, double hourlyRate) {
        this.sizeRank      = sizeRank;
        this.hourlyRate = hourlyRate;
    }

    public int    getSizeRank()      { return sizeRank; }
    public double getHourlyRate() { return hourlyRate; }
}
