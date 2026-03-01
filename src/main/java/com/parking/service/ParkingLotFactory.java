package com.parking.service;

import com.parking.model.ParkingSpot;
import com.parking.model.SpotSize;
import com.parking.repository.SpotRepository;
import com.parking.repository.TransactionRepository;

/**
 * Builds and configures a ParkingLotService with a pre-defined set of spots.
 */
public class ParkingLotFactory {

    private ParkingLotFactory() {}

    /**
     * Creates a lot with 3 floors.
     * Each floor has: 10 SMALL spots, 20 MEDIUM spots, 5 LARGE spots.
     * Total: 105 spots.
     */
    public static ParkingLotService createDefault() {
        SpotRepository spotRepo = new SpotRepository();

        for (int floor = 1; floor <= 3; floor++) {
            addSpots(spotRepo, floor, SpotSize.SMALL,  10);
            addSpots(spotRepo, floor, SpotSize.MEDIUM, 20);
            addSpots(spotRepo, floor, SpotSize.LARGE,   5);
        }

        return new ParkingLotService(spotRepo, new TransactionRepository());
    }

    private static void addSpots(SpotRepository repo, int floor, SpotSize size, int count) {
        for (int i = 1; i <= count; i++) {
            String id = String.format("F%d-%s-%03d", floor, size.name().charAt(0), i);
            repo.addSpot(new ParkingSpot(id, floor, size));
        }
    }
}
