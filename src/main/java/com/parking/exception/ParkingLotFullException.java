package com.parking.exception;

public class ParkingLotFullException extends RuntimeException {
    public ParkingLotFullException(String vehicleType) {
        super("No available spot for vehicle type: " + vehicleType);
    }
}
