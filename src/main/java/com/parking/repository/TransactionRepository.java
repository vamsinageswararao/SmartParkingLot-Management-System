package com.parking.repository;

import com.parking.model.ParkingTransaction;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for parking transactions.
 *
 * Two maps are maintained:
 *  - allTransactions : transactionId → transaction  (full history, never deleted)
 *  - activeByPlate   : licensePlate  → transaction  (only currently parked vehicles)
 *
 * On check-out, the record is removed from activeByPlate but kept in
 * allTransactions so billing history is always preserved.
 */
public class TransactionRepository {

    private final Map<String, ParkingTransaction> allTransactions = new ConcurrentHashMap<>();
    private final Map<String, ParkingTransaction> activeByPlate   = new ConcurrentHashMap<>();

    /** Save a new transaction at check-in. */
    public void save(ParkingTransaction tx) {
        allTransactions.put(tx.getTransactionId(), tx);
        activeByPlate.put(tx.getVehicle().getLicensePlate(), tx);
    }

    /** Find the ongoing session for a license plate. Empty if not currently parked. */
    public Optional<ParkingTransaction> findActiveByPlate(String licensePlate) {
        return Optional.ofNullable(activeByPlate.get(licensePlate.toUpperCase().trim()));
    }

    /** Remove from active index at check-out (transaction stays in history). */
    public void deactivate(ParkingTransaction tx) {
        activeByPlate.remove(tx.getVehicle().getLicensePlate());
    }

    public boolean isVehicleParked(String licensePlate) {
        return activeByPlate.containsKey(licensePlate.toUpperCase().trim());
    }

    public List<ParkingTransaction> getAllTransactions()    { return List.copyOf(allTransactions.values()); }
    public List<ParkingTransaction> getActiveTransactions() { return List.copyOf(activeByPlate.values()); }
}
