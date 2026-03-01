package com.parking.util;

import com.parking.model.VehicleType;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Calculates parking fees in INR based on duration and vehicle type.
 *
 * Billing rules:
 *   - Minimum charge is 1 hour (partial first hour is billed as a full hour).
 *   - Beyond that, time is billed per minute.
 *
 * Examples:
 *   CAR,        2h 30min  →  2.5 × ₹50  = ₹125.00
 *   MOTORCYCLE, 45 min    →  1h  × ₹20  =  ₹20.00  (minimum applied)
 *   BUS,        3h 00min  →  3.0 × ₹100 = ₹300.00
 */
public class FeeCalculator {

    private static final long MINIMUM_BILLING_MINUTES = 60;

    private FeeCalculator() {}

    /**
     * @param vehicleType determines the hourly rate
     * @param checkIn     entry timestamp
     * @param checkOut    exit timestamp
     * @return fee in INR, rounded to 2 decimal places
     */
    public static double calculate(VehicleType vehicleType,
                                   LocalDateTime checkIn,
                                   LocalDateTime checkOut) {

        if (!checkOut.isAfter(checkIn))
            throw new IllegalArgumentException("Check-out must be after check-in");

        long actualMinutes   = Duration.between(checkIn, checkOut).toMinutes();
        long billableMinutes = Math.max(actualMinutes, MINIMUM_BILLING_MINUTES);

        double hours  = billableMinutes / 60.0;
        double rawFee = hours * vehicleType.getHourlyRate();

        return Math.round(rawFee * 100.0) / 100.0;
    }
}
