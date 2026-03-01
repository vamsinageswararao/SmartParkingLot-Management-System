package com.parking.model;

import java.util.Objects;

/**
 * Represents a vehicle entering the parking lot.
 * Identified uniquely by its license plate.
 */
public class Vehicle {

    private final String      licensePlate;
    private final VehicleType type;

    public Vehicle(String licensePlate, VehicleType type) {
        if (licensePlate == null || licensePlate.isBlank())
            throw new IllegalArgumentException("License plate cannot be blank");
        if (type == null)
            throw new IllegalArgumentException("Vehicle type cannot be null");

        this.licensePlate = licensePlate.toUpperCase().trim();
        this.type         = type;
    }

    public String      getLicensePlate() { return licensePlate; }
    public VehicleType getType()         { return type; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle)) return false;
        return licensePlate.equals(((Vehicle) o).licensePlate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(licensePlate);
    }

    @Override
    public String toString() {
        return String.format("Vehicle[plate=%s, type=%s]", licensePlate, type);
    }
}
