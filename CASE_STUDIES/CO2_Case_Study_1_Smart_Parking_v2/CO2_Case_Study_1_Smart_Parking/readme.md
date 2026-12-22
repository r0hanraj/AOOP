# Case Study 1 (CO-2 / M3): Smart Parking Management System
**Course:** Advanced Object-Oriented Programming with Java | **A.Y.:** 2026–27  
**Student:** B. Rohan (2520030319)  
**Module Focus:** Design by Contract (DbC), Interfaces, Contract Testing & Caller vs. Implementer Fault Analysis

---

## 1. Overview
This project designs and implements the university Smart Parking Management System (`SpotAllocator`) using **Design by Contract (DbC)**. The complete contract—preconditions, postconditions, three class invariants, and six non-signature contract clauses—is documented in `SpotAllocator.java` before any concrete logic is written.

Three different allocation strategies satisfy the same contract, and one shared contract-testing suite (`SpotAllocatorContractTest`) tests all three plus an intentionally defective `SaboteurSpotAllocator`.

---

## 2. How to Compile and Run
Requires **Java 17 or newer** (no external libraries). Open PowerShell or WSL inside this folder:

```bash
javac *.java
java Main
```

`Main.java` executes the shared 6-test suite against all three valid implementations (expected: **6/6 PASS** each), runs it against `SaboteurSpotAllocator` (expected: **FAIL** on Tests 2, 3, 4, and 5), and prints a quick comparison for an EV vehicle across First-Fit and Zone-Priority.

---

## 3. Tech Stack & Java Features Used
- **Javadoc-first Interface Contract:** Formal DbC specification directly on `SpotAllocator`.
- **Java 17+ `record` & `enum`:** Immutable `Vehicle` and `AllocationTicket` snapshots plus closed `VehicleType` and `ZoneRestriction` sets.
- **Switch Expressions, `Optional` & Streams:** Compatibility rules in `ParkingSpot`, absent-spot handling without `null`, and comparator-based spot selection.
- **Concurrency & Collections:** `synchronized` public operations with `ArrayList`, `HashMap`, and `HashSet`.
- **Functional Test Harness:** `Function<List<ParkingSpot>, SpotAllocator>` lets `SpotAllocatorContractTest` verify any implementation without altering test code.

---

## 4. CO-2 Topic Mapping (Requirement → Concept → Java Implementation)
| Case Study Requirement | CO-2 Topic Mapped | Java Files | How It Is Applied |
|---|---|---|---|
| Define preconditions, postconditions, class invariants & 6 extra clauses before coding | Design by Contract (DbC) & Javadoc-first interface | `SpotAllocator.java` | Documents caller preconditions (non-null vehicle, not already parked, non-blank `spotId`), implementer postconditions (returns `Optional`, updates counts accurately), **INV-1** (capacity conservation), **INV-2** (no double allocation), **INV-3** (restriction compliance), and 6 extra clauses (null handling, failure atomicity, immutability/no aliasing, duplicate rejection, thread safety, idempotent release). |
| Prevent callers from mutating internal allocator state | Immutability / non-aliasing contract clause | `Vehicle.java`, `AllocationTicket.java`, `ParkingSpot.java`, `VehicleType.java`, `ZoneRestriction.java` | `Vehicle` and `AllocationTicket` are immutable records; `ParkingSpot` restricts `occupy()`/`vacate()` to package visibility and encapsulates restriction checks via `isCompatibleWith()`. |
| Build three distinct implementations under the same rules | Interface-based polymorphism & substitutable implementations | `FirstFitSpotAllocator.java`, `ZonePrioritySpotAllocator.java`, `LeastUsedSpotAllocator.java` | All three uphold the exact same contract and synchronization; they vary only in selection policy (first free compatible spot, dedicated zone/closest priority, or lowest historical `allocationCount`). |
| Evaluate all implementations with one common suite | Reusable contract testing | `SpotAllocatorContractTest.java`, `Main.java` | Accepts `Function<List<ParkingSpot>, SpotAllocator>` and runs 6 contract tests unchanged: (1) null vehicle rejected, (2) capacity invariant on allocate & release, (3) restriction compliance, (4) duplicate vehicle rejected, (5) non-null `Optional.empty()` when full, and (6) idempotent release. |
| Catch broken code & distinguish caller vs. implementer faults | Saboteur testing & violation attribution | `SaboteurSpotAllocator.java`, `Case_Study_1_CO2_Solution.pdf` | Injects 4 defects (no duplicate check, ignores `isCompatibleWith`, returns `null` when full, forgets to decrement `fakeOccupied` on release) and fails Tests 2, 3, 4, and 5; PDF maps each violation to either **Caller** (preconditions) or **Implementer** (postconditions/invariants). |

---

## 5. Files in This Folder (12 Java Files + Docs)
| Group | Files |
|---|---|
| **Domain Types** | `VehicleType.java`, `ZoneRestriction.java`, `Vehicle.java`, `ParkingSpot.java`, `AllocationTicket.java` |
| **Contract Interface** | `SpotAllocator.java` |
| **Valid Implementations** | `FirstFitSpotAllocator.java`, `ZonePrioritySpotAllocator.java`, `LeastUsedSpotAllocator.java` |
| **Saboteur, Tests & Runner** | `SaboteurSpotAllocator.java`, `SpotAllocatorContractTest.java`, `Main.java` |
| **Documentation** | `readme.md`, `Case_Study_1_CO2_Solution.pdf` |
