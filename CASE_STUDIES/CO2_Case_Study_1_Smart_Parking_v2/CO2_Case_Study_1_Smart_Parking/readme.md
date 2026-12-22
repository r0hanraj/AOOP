# Case Study 1 (CO2 / M3): Smart Parking Management System
### Design by Contract (DbC) & Reusable Contract Testing in Java

## 1. Overview
This project implements the university Smart Parking Management System (`SpotAllocator`) using **Design by Contract (DbC)**. Before writing any implementation, the contract is defined in `SpotAllocator.java` with explicit **preconditions**, **postconditions**, **class invariants**, and **six non-signature contract clauses**.

Three distinct implementations satisfy the exact same contract, and a shared contract-testing suite (`SpotAllocatorContractTest`) verifies all three—as well as catching an intentionally defective `SaboteurSpotAllocator`.

## 2. How to Run
Requires Java 17 or newer. Open a terminal inside this folder:

    javac *.java
    java Main

## 3. Files in This Folder
| Group | Files |
|---|---|
| Domain Types | `VehicleType.java`, `ZoneRestriction.java`, `Vehicle.java`, `ParkingSpot.java`, `AllocationTicket.java` |
| Contract Interface | `SpotAllocator.java` |
| Valid Implementations | `FirstFitSpotAllocator.java`, `ZonePrioritySpotAllocator.java`, `LeastUsedSpotAllocator.java` |
| Saboteur & Contract Tests | `SaboteurSpotAllocator.java`, `SpotAllocatorContractTest.java`, `Main.java` |
| Documentation & Solution | `readme.md`, `Case_Study_1_CO2_Solution.pdf` |

## 4. Contract Summary
- **Preconditions (Caller):** Non-null `Vehicle`, non-blank `spotId`, vehicle not already parked.
- **Postconditions (Implementer):** Never returns `null` (uses `Optional`), increments/decrements occupancy accurately, allocates only compatible free spots.
- **Class Invariants:**
  1. `totalSpots() == availableSpots() + occupiedSpots()`
  2. No double allocation of a spot or a vehicle plate.
  3. Every occupied spot satisfies its `ZoneRestriction`.
- **Six Additional Clauses:** Null-handling policy, failure atomicity, ticket immutability/no aliasing, duplicate-allocation rejection, thread-safety, and idempotent release failure.

## 5. Implementations Compared
| Implementation | Allocation Strategy | Contract Compliance |
|---|---|---|
| `FirstFitSpotAllocator` | Picks first free compatible spot in order | PASS (6/6) |
| `ZonePrioritySpotAllocator` | Prefers dedicated zone (`EV_ONLY`, `FACULTY_ONLY`) then closest priority | PASS (6/6) |
| `LeastUsedSpotAllocator` | Picks compatible spot with lowest historical usage count | PASS (6/6) |
| `SaboteurSpotAllocator` | Intentionally violates INV-1, INV-2, INV-3, Postcondition 1 | FAIL (caught by suite) |
