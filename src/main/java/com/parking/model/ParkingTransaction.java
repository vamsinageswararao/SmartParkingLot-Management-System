package com.parking.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Records a single parking session from check in to check out.
 * checkOutTime and feeCharged are null while the vehicle is still parked.
 */
public class ParkingTransaction {

    private final String        transactionId;
    private final Vehicle       vehicle;
    private final ParkingSpot   spot;
    private final LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;
    private Double        feeCharged;

    public ParkingTransaction(Vehicle vehicle, ParkingSpot spot, LocalDateTime checkInTime) {
        this.transactionId = UUID.randomUUID().toString();
        this.vehicle       = vehicle;
        this.spot          = spot;
        this.checkInTime   = checkInTime;
    }

    /** Called at check-out to finalise the session. */
    public void checkOut(LocalDateTime checkOutTime, double fee) {
        if (this.checkOutTime != null)
            throw new IllegalStateException("Transaction already checked out: " + transactionId);
        this.checkOutTime = checkOutTime;
        this.feeCharged   = fee;
    }

    /** Returns true if the vehicle is still parked. */
    public boolean isActive() {
        return checkOutTime == null;
    }

    public String        getTransactionId() { return transactionId; }
    public Vehicle       getVehicle()       { return vehicle; }
    public ParkingSpot   getSpot()          { return spot; }
    public LocalDateTime getCheckInTime()   { return checkInTime; }

    @Override
    public String toString() {
        String fee     = (feeCharged   != null) ? String.format("₹%.2f", feeCharged)  : "PENDING";
        String checkOut = (checkOutTime != null) ? checkOutTime.toString()              : "ACTIVE";
        return String.format(
            "Transaction[id=%.8s | plate=%-14s | spot=%-10s | in=%s | out=%-19s | fee=%s]",
            transactionId,
            vehicle.getLicensePlate(),
            spot.getSpotId(),
            checkInTime,
            checkOut,
            fee);
    }
}
