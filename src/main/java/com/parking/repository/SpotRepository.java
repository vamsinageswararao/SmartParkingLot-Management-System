package com.parking.repository;

import com.parking.model.ParkingSpot;
import com.parking.model.SpotSize;
import com.parking.model.VehicleType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory store for parking spots.
 *
 * Two data structures are maintained:
 *  - spotMap     : spotId → ParkingSpot  (primary store, O(1) lookup by id)
 *  - sizeIndex   : SpotSize → TreeMap(floor → spots)  (for efficient allocation)
 *
 * The TreeMap keeps floors in ascending order so the allocation algorithm
 * naturally prefers lower floors (closer to the entrance).
 */
public class SpotRepository {

    private final Map<String, ParkingSpot> spotMap = new ConcurrentHashMap<>();

    // Secondary index used by the allocation algorithm
    private final Map<SpotSize, TreeMap<Integer, List<ParkingSpot>>> sizeIndex
            = new ConcurrentHashMap<>();

    public SpotRepository() {
        for (SpotSize size : SpotSize.values()) {
            sizeIndex.put(size, new TreeMap<>());
        }
    }

    /** Register a spot during parking lot setup. */
    public void addSpot(ParkingSpot spot) {
        spotMap.put(spot.getSpotId(), spot);
        sizeIndex.get(spot.getSize())
                 .computeIfAbsent(spot.getFloor(),
                         k -> Collections.synchronizedList(new ArrayList<>()))
                 .add(spot);
    }

    /**
     * Finds the best available spot for the given vehicle type.
     *
     * Algorithm:
     *   1. Try SpotSize values from SMALL → LARGE (prefer tighter fit).
     *   2. For each size, scan floors in ascending order (lower floor first).
     *   3. Return the first spot that is currently available.
     *
     * This ensures motorcycles don't waste large spots, and all vehicles
     * park as close to the ground floor as possible.
     */
    public Optional<ParkingSpot> findAvailableSpot(VehicleType vehicleType) {
        for (SpotSize size : SpotSize.values()) {
            if (!size.canFit(vehicleType)) continue;

            for (Map.Entry<Integer, List<ParkingSpot>> entry : sizeIndex.get(size).entrySet()) {
                for (ParkingSpot spot : entry.getValue()) {
                    if (spot.isAvailable()) {
                        return Optional.of(spot);
                    }
                }
            }
        }
        return Optional.empty();
    }

    public Optional<ParkingSpot> findById(String spotId) {
        return Optional.ofNullable(spotMap.get(spotId));
    }

    /** Availability count grouped by floor and size — for the display board. */
    public Map<String, Long> getAvailabilitySummary() {
        return spotMap.values().stream()
                .filter(ParkingSpot::isAvailable)
                .collect(Collectors.groupingBy(
                        s -> String.format("Floor %d | %-6s", s.getFloor(), s.getSize()),
                        TreeMap::new,
                        Collectors.counting()));
    }

    public int  totalSpots()     { return spotMap.size(); }
    public long availableSpots() {
        return spotMap.values().stream().filter(ParkingSpot::isAvailable).count();
    }
}
