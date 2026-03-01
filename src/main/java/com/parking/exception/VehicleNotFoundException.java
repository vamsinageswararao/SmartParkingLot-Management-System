package com.parking.exception;

public class VehicleNotFoundException extends RuntimeException {
    public VehicleNotFoundException(String licensePlate) {
        super("No active parking session found for: " + licensePlate);
    }
}
