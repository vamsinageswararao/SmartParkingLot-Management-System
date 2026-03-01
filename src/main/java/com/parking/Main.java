package com.parking;

import com.parking.model.Vehicle;
import com.parking.model.VehicleType;
import com.parking.model.ParkingTransaction;
import com.parking.service.ParkingLotFactory;
import com.parking.service.ParkingLotService;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entry point — demonstrates the Smart Parking Lot system end-to-end.
 *
 * Scenarios covered:
 *   1. Multiple vehicles of different types check in
 *   2. Real-time availability is displayed after check-ins
 *   3. Vehicles check out with fees calculated in Rupees
 *   4. Availability updates after check-outs
 *   5. Can handle multiple vehicles entering or exiting simultaneously - refer ParkingLotService
 *   6. Error handling — duplicate entry and unknown vehicle
 *   7. Full transaction(vehicle checked in & out) history at the end
 */
public class Main {

    public static void main(String[] args) {

        // ParkingLot Setup
        ParkingLotService lot = ParkingLotFactory.createDefault();

        printHeader("SMART PARKING LOT SYSTEM");
        System.out.printf("  Floors: 3  |  Spots per floor: 10 SMALL, 20 MEDIUM, 5 LARGE%n");
        System.out.printf("  Total spots: %d%n", lot.totalSpots());
        System.out.printf("  Rates  :  Motorcycle ₹20/hr  |  Car ₹50/hr  |  Bus ₹100/hr%n");
        System.out.printf("  Minimum billing: 1 hour%n");

        // Vehicles
        Vehicle moto1 = new Vehicle("MH-12-AB-0001", VehicleType.MOTORCYCLE);
        Vehicle moto2 = new Vehicle("MH-12-AB-0002", VehicleType.MOTORCYCLE);
        Vehicle car1  = new Vehicle("KA-01-CD-1111", VehicleType.CAR);
        Vehicle car2  = new Vehicle("KA-01-CD-2222", VehicleType.CAR);
        Vehicle car3  = new Vehicle("DL-03-EF-3333", VehicleType.CAR);
        Vehicle bus1  = new Vehicle("TN-07-GH-9999", VehicleType.BUS);

        // Fixed base time so output is deterministic
        LocalDateTime base = LocalDateTime.now();

        // Check-in scenarios at different times
        printHeader("CHECK-INS");
        lot.checkIn(moto1, base);
        lot.checkIn(moto2, base.plusMinutes(5));
        lot.checkIn(car1,  base.plusMinutes(10));
        lot.checkIn(car2,  base.plusMinutes(15));
        lot.checkIn(car3,  base.plusMinutes(20));
        lot.checkIn(bus1,  base.plusMinutes(25));

        // Availability after check-ins
        printHeader("AVAILABILITY AFTER CHECK-INS");
        printAvailability(lot);

        // Check-outs
        printHeader("CHECK-OUTS");

        // Motorcycle 1: 45 min → minimum 1h → ₹20
        lot.checkOut(moto1.getLicensePlate(), base.plusMinutes(45));

        // Motorcycle 2: 2h 30min → ₹50
        lot.checkOut(moto2.getLicensePlate(), base.plusMinutes(5).plusHours(2).plusMinutes(30));

        // Car 1: 1h exactly → ₹50
        lot.checkOut(car1.getLicensePlate(), base.plusMinutes(10).plusHours(1));

        // Car 2: 3h 15min → ₹162.50
        lot.checkOut(car2.getLicensePlate(), base.plusMinutes(15).plusHours(3).plusMinutes(15));

        // Car 3: 30 min → minimum 1h → ₹50
        lot.checkOut(car3.getLicensePlate(), base.plusMinutes(20).plusMinutes(30));

        // Bus 1: 4h → ₹400
        lot.checkOut(bus1.getLicensePlate(), base.plusMinutes(25).plusHours(4));

        // Availability after check-outs
        printHeader("AVAILABILITY AFTER CHECK-OUTS");
        printAvailability(lot);

        // Error handling
        printHeader("ERROR HANDLING");

        // Attempt to check in a vehicle that is already parked
        Vehicle car4 = new Vehicle("DL-09-XY-5050", VehicleType.CAR);
        lot.checkIn(car4, base.plusHours(5));
        try {
            lot.checkIn(car4, base.plusHours(5).plusMinutes(1)); // duplicate
        } catch (Exception e) {
            System.out.println("  [Expected Error] " + e.getMessage());
        }

        // Attempt to check out a vehicle that was never checked in
        try {
            lot.checkOut("XX-00-ZZ-0000", base.plusHours(6));
        } catch (Exception e) {
            System.out.println("  [Expected Error] " + e.getMessage());
        }

        lot.checkOut(car4.getLicensePlate(), base.plusHours(5).plusHours(2));

        // Transaction history
        printHeader("COMPLETED TRANSACTIONS");
        lot.getAllTransactions().stream()
                .filter(tx -> !tx.isActive())
                .forEach(tx -> System.out.println("  " + tx));
    }

    // Helpers

    private static void printHeader(String title) {
        System.out.println();
        System.out.println("<===="+title+"====>");
    }

    private static void printAvailability(ParkingLotService lot) {
        System.out.printf("  Available: %d / %d spots%n", lot.availableSpots(), lot.totalSpots());
        for (Map.Entry<String, Long> entry : lot.getAvailabilitySummary().entrySet()) {
            System.out.printf("    %-20s → %d free%n", entry.getKey(), entry.getValue());
        }
    }
}
