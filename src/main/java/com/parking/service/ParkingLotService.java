package com.parking.service;

import com.parking.exception.ParkingLotFullException;
import com.parking.exception.VehicleAlreadyParkedException;
import com.parking.exception.VehicleNotFoundException;
import com.parking.model.*;
import com.parking.repository.SpotRepository;
import com.parking.repository.TransactionRepository;
import com.parking.util.FeeCalculator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Core service that handles check-in, check-out, and availability queries.
 *
 * Concurrency: spot reservation uses AtomicBoolean.compareAndSet inside
 * ParkingSpot.occupy(), so two vehicles arriving at the same time can never
 * be assigned the same spot. If a race occurs, the losing thread retries.
 */
public class ParkingLotService {

    private final SpotRepository        spotRepo;
    private final TransactionRepository txRepo;

    public ParkingLotService(SpotRepository spotRepo, TransactionRepository txRepo) {
        this.spotRepo = spotRepo;
        this.txRepo   = txRepo;
    }

    /**
     * Check in a vehicle: find the best available spot and record the session.
     */
    public void checkIn(Vehicle vehicle, LocalDateTime checkInTime) {
        if (txRepo.isVehicleParked(vehicle.getLicensePlate()))
            throw new VehicleAlreadyParkedException(vehicle.getLicensePlate());

        // Retry loop handles the rare case where two threads pick the same spot
        while (true) {
            ParkingSpot spot = spotRepo.findAvailableSpot(vehicle.getType())
                    .orElseThrow(() -> new ParkingLotFullException(vehicle.getType().name()));

            if (spot.occupy()) {
                ParkingTransaction tx = new ParkingTransaction(vehicle, spot, checkInTime);
                txRepo.save(tx);
                System.out.printf("[CHECK-IN]  %-14s → spot %-10s  floor %d%n",
                        vehicle.getLicensePlate(), spot.getSpotId(), spot.getFloor());
                return;
            }
        }
    }

    /**
     * Check out a vehicle: calculate the fee in INR and free the spot.
     */
    public void checkOut(String licensePlate, LocalDateTime checkOutTime) {
        ParkingTransaction tx = txRepo.findActiveByPlate(licensePlate)
                .orElseThrow(() -> new VehicleNotFoundException(licensePlate));

        double fee = FeeCalculator.calculate(
                tx.getVehicle().getType(),
                tx.getCheckInTime(),
                checkOutTime);

        tx.checkOut(checkOutTime, fee);
        txRepo.deactivate(tx);
        tx.getSpot().vacate();

        System.out.printf("[CHECK-OUT] %-14s ← spot %-10s  fee: ₹%.2f%n",
                licensePlate, tx.getSpot().getSpotId(), fee);
    }

    public Map<String, Long>            getAvailabilitySummary() { return spotRepo.getAvailabilitySummary(); }
    public long                         availableSpots()         { return spotRepo.availableSpots(); }
    public int                          totalSpots()             { return spotRepo.totalSpots(); }
    public List<ParkingTransaction>     getAllTransactions()      { return txRepo.getAllTransactions(); }
}
