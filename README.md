# Smart Parking Lot System

A low-level design implementation of a smart parking lot backend in Java.  
Built as an assignment project demonstrating object-oriented design, layered architecture, and core Java concepts.

---

## Problem Statement

Design a backend system for a multi-floor urban parking lot that:
- Automatically assigns parking spots based on vehicle size
- Records check-in and check-out times for every vehicle
- Calculates parking fees in INR based on duration and vehicle type
- Updates spot availability in real time as vehicles enter and leave

---

## Project Structure

```
smart-parking/
├── pom.xml
└── src/main/java/com/parking/
    ├── Main.java                          # Entry point and demo
    ├── model/
    │   ├── VehicleType.java               # Enum: MOTORCYCLE, CAR, BUS
    │   ├── SpotSize.java                  # Enum: SMALL, MEDIUM, LARGE
    │   ├── Vehicle.java                   # Vehicle entity
    │   ├── ParkingSpot.java               # Parking spot entity
    │   └── ParkingTransaction.java        # Parking session record
    ├── repository/
    │   ├── SpotRepository.java            # In-memory spot store
    │   └── TransactionRepository.java     # In-memory transaction store
    ├── service/
    │   ├── ParkingLotService.java         # Core business logic
    │   └── ParkingLotFactory.java         # Lot setup and configuration
    ├── util/
    │   └── FeeCalculator.java             # Fee calculation logic
    └── exception/
        ├── ParkingLotFullException.java
        ├── VehicleAlreadyParkedException.java
        └── VehicleNotFoundException.java
```

---

## How to Run

**Prerequisites:** Java 11+, Maven 3.6+

```bash
# Clone or extract the project, then:
cd smart-parking

# Compile and run
mvn compile exec:java -Dexec.mainClass="com.parking.Main"

# Or build a JAR and run it
mvn package
java -jar target/smart-parking-1.0.0.jar
```

---

## Parking Lot Configuration

| Setting         | Value                                  |
|-----------------|----------------------------------------|
| Floors          | 3                                      |
| Spots per floor | 10 SMALL + 20 MEDIUM + 5 LARGE = 35   |
| Total spots     | 105                                    |
| Spot ID format  | `F<floor>-<S/M/L>-<number>` e.g. `F1-M-001` |

---

## Vehicle Types & Rates

| Vehicle Type | Hourly Rate | Compatible Spot Sizes     |
|--------------|-------------|---------------------------|
| MOTORCYCLE   | ₹20 / hr    | SMALL, MEDIUM, LARGE      |
| CAR          | ₹50 / hr    | MEDIUM, LARGE             |
| BUS          | ₹100 / hr   | LARGE only                |

---

## Fee Calculation Rules

- **Minimum charge:** 1 hour (even if parked for less than 60 minutes)
- **Beyond 1 hour:** billed per minute, pro-rated

**Examples:**

| Vehicle     | Duration  | Calculation          | Fee      |
|-------------|-----------|----------------------|----------|
| MOTORCYCLE  | 45 min    | 1h min × ₹20         | ₹20.00   |
| MOTORCYCLE  | 2h 30min  | 2.5 × ₹20            | ₹50.00   |
| CAR         | 1h 00min  | 1.0 × ₹50            | ₹50.00   |
| CAR         | 3h 15min  | 3.25 × ₹50           | ₹162.50  |
| BUS         | 4h 00min  | 4.0 × ₹100           | ₹400.00  |

---

## Design Aspects

### 1. Data Model

Three core entities map to database tables:

**`vehicles`**
| Column        | Type        |
|---------------|-------------|
| license_plate | VARCHAR(20) PK |
| vehicle_type  | ENUM        |

**`parking_spots`**
| Column      | Type    |
|-------------|---------|
| spot_id     | VARCHAR PK |
| floor       | INT     |
| size        | ENUM    |
| is_occupied | BOOLEAN |

**`parking_transactions`**
| Column          | Type           |
|-----------------|----------------|
| transaction_id  | VARCHAR(36) PK |
| license_plate   | VARCHAR FK     |
| spot_id         | VARCHAR FK     |
| check_in_time   | TIMESTAMP      |
| check_out_time  | TIMESTAMP NULL |
| fee_charged     | DECIMAL NULL   |

`check_out_time` and `fee_charged` are `null` while the vehicle is still parked.

---

### 2. Spot Allocation Algorithm

Implemented in `SpotRepository.findAvailableSpot()`.

**Goal:** assign the *best* available spot — smallest compatible size, lowest floor.

**Steps:**
1. Iterate `SpotSize` values from `SMALL` → `LARGE`.  
   Skip any size that cannot physically fit the vehicle.
2. For each compatible size, scan floors in ascending order (Floor 1 first).  
   A `TreeMap<floor, List<spots>>` keeps floors automatically sorted.
3. Return the first spot where `isAvailable()` is true.

This ensures motorcycles don't take up large spots unnecessarily, and all vehicles park as close to the ground floor (entrance) as possible.

---

### 3. Fee Calculation Logic

Implemented in `FeeCalculator.calculate()` (stateless utility class).

```
actualMinutes   = checkOutTime - checkInTime  (in minutes)
billableMinutes = max(actualMinutes, 60)       (minimum 1 hour)
hours           = billableMinutes / 60.0
fee             = hours × vehicleType.hourlyRateINR
```

The hourly rate is stored directly on the `VehicleType` enum so the rule stays close to the data it describes.

---

### 4. Concurrency Handling

Two mechanisms prevent double-booking when multiple vehicles arrive simultaneously:

**`AtomicBoolean` in `ParkingSpot`**  
`occupy()` calls `compareAndSet(false, true)` — an atomic CPU-level instruction that reads and writes in one uninterruptible step. Only one thread can win this for any given spot.

**Retry loop in `ParkingLotService.checkIn()`**  
If a thread loses the CAS race (another thread grabbed the spot first), it loops back and finds the next available spot. No thread is blocked or waiting — this is *optimistic concurrency*.

**`ConcurrentHashMap` in repositories**  
Allows multiple threads to read and write simultaneously without a global lock.

---

## Class Responsibilities

| Class                    | Responsibility                                              |
|--------------------------|-------------------------------------------------------------|
| `Vehicle`                | Immutable entity holding plate and type                     |
| `ParkingSpot`            | Tracks its own availability atomically                      |
| `ParkingTransaction`     | Represents one parking session (check-in → check-out)      |
| `VehicleType`            | Enum defining vehicle sizes and INR rates                   |
| `SpotSize`               | Enum defining spot sizes and compatibility rules            |
| `SpotRepository`         | Stores spots; runs the allocation algorithm                 |
| `TransactionRepository`  | Stores sessions; indexes active sessions by plate           |
| `ParkingLotService`      | Orchestrates check-in, check-out, and availability queries  |
| `ParkingLotFactory`      | Builds and configures the lot at startup                    |
| `FeeCalculator`          | Pure utility for INR fee computation                        |

---

## Sample Output

```
┌─────────────────────────────────────────────────┐
│  SMART PARKING LOT SYSTEM                       │
└─────────────────────────────────────────────────┘
  Floors: 3  |  Spots per floor: 10 SMALL, 20 MEDIUM, 5 LARGE
  Total spots: 105
  Rates  :  Motorcycle ₹20/hr  |  Car ₹50/hr  |  Bus ₹100/hr
  Minimum billing: 1 hour

┌─────────────────────────────────────────────────┐
│  CHECK-INS                                      │
└─────────────────────────────────────────────────┘
[CHECK-IN]  MH-12-AB-0001  → spot F1-S-001   floor 1
[CHECK-IN]  MH-12-AB-0002  → spot F1-S-002   floor 1
[CHECK-IN]  KA-01-CD-1111  → spot F1-M-001   floor 1
...

┌─────────────────────────────────────────────────┐
│  CHECK-OUTS                                     │
└─────────────────────────────────────────────────┘
[CHECK-OUT] MH-12-AB-0001  ← spot F1-S-001   fee: ₹20.00
[CHECK-OUT] KA-01-CD-2222  ← spot F1-M-002   fee: ₹162.50
[CHECK-OUT] TN-07-GH-9999  ← spot F1-L-001   fee: ₹400.00
```

---

## Assignment Coverage

| Requirement                  | Where Implemented                              |
|------------------------------|------------------------------------------------|
| Spot allocation by size      | `SpotRepository.findAvailableSpot()`           |
| Check-in recording           | `ParkingLotService.checkIn()`                  |
| Check-out recording          | `ParkingLotService.checkOut()`                 |
| Fee calculation (INR)        | `FeeCalculator.calculate()`                    |
| Real-time availability       | `ParkingSpot.vacate()` + `SpotRepository`      |
| Concurrency handling         | `AtomicBoolean.compareAndSet()` + retry loop   |
| Custom exceptions            | `exception/` package (3 exception classes)     |
| Layered architecture         | model → repository → service → Main            |
