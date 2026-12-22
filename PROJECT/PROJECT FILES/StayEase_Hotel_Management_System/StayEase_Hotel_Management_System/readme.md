# StayEase – Hotel Management System for Online Room Booking and Guest Services
**Course:** Advanced Object-Oriented Programming (Java) | **A.Y.:** 2026–27  
**Team:** B. Rohan (2520030319), P. Shivasai (2520030596), Ch. Suraj (2520030355)  
**Guide:** Dr. D. Pratima, Assistant Professor, CSE (KL University)

---

## 1. Overview
**StayEase** is a modular Java application that automates daily hotel operations across six core modules:
1. **Room Management** (Standard, Deluxe, Suite categories, rates, maintenance status)
2. **Guest Registration** (validated contact details)
3. **Reservations** (date-range availability search, double-booking prevention, cancellation)
4. **Stay Management** (Check-in and Check-out lifecycle enforcement)
5. **Billing & Invoices** (polymorphic room tariffs, extra guest service charges, Cash/Card/UPI payments)
6. **Operational Reports** (occupancy counts and total revenue)

Records are persisted automatically to CSV files inside `data/` using Java File Handling (`FileStorageService`), and an optional SQL schema (`schema.sql`) is included for JDBC extension.

---

## 2. How to Compile and Run
Requires **Java 17 or newer** (no external libraries required). Open PowerShell or WSL inside this folder:

```bash
javac *.java
java Main
```

From the main menu, select:
- **1** — Administrator Portal (manage rooms, rates, maintenance, staff, operational reports)
- **2** — Guest / Receptionist Portal (search rooms, register guest, reserve, cancel, check-in, check-out & invoice)
- **3** — Run Automated End-to-End Demo (useful for viva and quick verification)

---

## 3. Course Outcome (CO) Topic Mapping

### CO-1: Domain Modeling – Self-Enforcing Objects, Entities vs. Value Objects & Invariants
| CO-1 Topic Used | Classes / Files in StayEase | How It Is Applied |
|---|---|---|
| **Domain Invariants** | `DateRange.java`, `Room.java`, `Guest.java`, `HotelService.java` | Enforces `checkOut > checkIn` (at least 1 night), positive room rates and payments, valid email/phone formats, and prevents overlapping reservations for the same room. |
| **Self-Enforcing Objects (Encapsulation)** | `Room.java`, `Guest.java`, `Staff.java`, `Reservation.java`, `DateRange.java`, `Invoice.java` | All fields are `private`; constructors and mutators validate inputs immediately to prevent invalid object states. |
| **Entities vs. Value Objects** | **Entities:** `Room`, `Guest`, `Staff`, `Reservation`<br>**Value Objects / Enums / Records:** `DateRange`, `RoomType`, `ReservationStatus`, `Invoice` | Entities carry unique IDs (`roomNumber`, `guestId`, `reservationId`) and lifecycles; `DateRange` is immutable and implements `equals`/`hashCode`, `RoomType` and `ReservationStatus` are enums, and `Invoice` is an immutable billing snapshot. |
| **Making Illegal States Unrepresentable** | `DateRange.java`, `Reservation.java`, `ReservationStatus.java` | Half-open `[checkIn, checkOut)` intervals reject inverted or zero-night ranges while allowing same-day check-out/check-in; `Reservation` blocks cancelling after check-in or checking out before check-in. |
| **Consistency Boundary (Availability Rule)** | `HotelService.java` (`isRoomAvailable`, `createReservation`) | Centralizes room-availability and overlap checking before confirming any booking. |

---

### CO-2: Design by Contract, SOLID Principles, Interfaces & Abstract Classes
| CO-2 Topic Used | Classes / Files in StayEase | How It Is Applied |
|---|---|---|
| **Design by Contract (Preconditions, Postconditions, Invariants)** | `DateRange.java`, `Room.java`, `Reservation.java`, `PaymentMethod.java` | Methods enforce preconditions (non-null inputs, `nights >= 1`, `amount > 0`, valid current status) and maintain consistent postconditions and invariants. |
| **Single Responsibility Principle (SRP)** | `HotelRegistry.java`, `FileStorageService.java`, `HotelService.java`, `RoomFactory.java`, `Invoice.java` | Storage, in-memory registry, object creation, invoice formatting, and booking business logic each live in separate, focused classes. |
| **Open/Closed Principle (OCP)** | `Room.java` subclasses & `PaymentMethod.java` implementations | Adding a new room category (e.g., `PenthouseRoom`) or payment mode (e.g., `WalletPayment`) involves adding a new class (plus wiring in the corresponding factory) without modifying checkout or billing logic. |
| **Liskov Substitution Principle (LSP)** | `StandardRoom`, `DeluxeRoom`, `SuiteRoom` (substituting `Room`/`Bookable`); `CashPayment`, `CardPayment`, `UpiPayment` (substituting `PaymentMethod`) | Each concrete room or payment implementation works wherever its parent abstraction is expected, without `instanceof` checks, empty overrides, or unexpected exceptions. |
| **Interface Segregation Principle (ISP)** | `Bookable.java`, `PaymentMethod.java` | Small, role-based interfaces keep booking contracts and payment contracts separate so clients only depend on what they use. |
| **Abstract Classes, Interfaces, Inheritance & Polymorphism** | `Bookable.java`, `Room.java`, `StandardRoom.java`, `DeluxeRoom.java`, `SuiteRoom.java` | Abstract `Room` shares common state and validation; each concrete room overrides `calculateTariff(int nights)`, `getAmenities()`, and `getTaxRatePercent()` polymorphically. |

---

### CO-3: Failure as a First-Class Design Concern, Coupling/Cohesion, Design Patterns & Functional Programming
| CO-3 Topic Used | Classes / Files in StayEase | How It Is Applied |
|---|---|---|
| **Failure as a First-Class Design Concern (Exception Hierarchy)** | `StayEaseException.java`, `InvalidDateRangeException.java`, `RoomNotAvailableException.java`, `InvalidBookingStateException.java`, `EntityNotFoundException.java` | Models domain failures as explicit custom exceptions rather than silent error codes. |
| **Low Coupling, High Cohesion & Small Blast Radius** | Modular separation across `Room`, `HotelService`, `FileStorageService`, `HotelRegistry` | Changing CSV storage to JDBC (`schema.sql`) or modifying room pricing stays mostly localized to its own module. |
| **Dependency Injection & Composition Root** | `Main.java` -> `HotelService(registry, storage)` | `Main.java` acts as the composition root, wiring `HotelRegistry` and `FileStorageService` into `HotelService` via constructor injection. |
| **Creational Pattern: Factory** | `RoomFactory.java`, `PaymentFactory.java` | Centralizes creation of `StandardRoom`/`DeluxeRoom`/`SuiteRoom` and `CashPayment`/`CardPayment`/`UpiPayment`, hiding concrete constructors from callers. |
| **Creational Pattern: Singleton** | `HotelRegistry.java` | Thread-safe double-checked locking Singleton providing a single central registry for rooms, guests, staff, reservations, and invoices. |
| **Behavioural Pattern: Strategy** | `PaymentMethod.java`, `CashPayment.java`, `CardPayment.java`, `UpiPayment.java` | Swaps payment-processing algorithms at runtime during guest check-out. |
| **Explicit State Machine (Replacing Boolean Flags)** | `ReservationStatus.java`, `Reservation.java` | Replaces fragile boolean flags (`isCheckedIn`, `isCancelled`) with explicit states (`CONFIRMED`, `CHECKED_IN`, `CHECKED_OUT`, `CANCELLED`) and guarded transitions. |
| **Functional Programming & Java Streams** | `HotelService.java` (`generateOperationalReport`), `Main.java` | Uses Java Streams (`filter`, `count`, `mapToDouble`, `sum`) for operational reporting and method references (`forEach(System.out::println)`) for display. |
| **Collections Framework & Persistence** | `HotelRegistry.java` (`LinkedHashMap`), `FileStorageService.java`, `schema.sql` | Uses `LinkedHashMap` and `ArrayList` for lookups and ordering, backed by automatic CSV file persistence in `data/` and an optional JDBC schema. |

---

## 4. Project File Structure

| Layer / Module | Files |
|---|---|
| **Entry Point & Portals** | `Main.java` |
| **Core Service & Registry** | `HotelService.java`, `HotelRegistry.java` |
| **Room Hierarchy** | `Bookable.java`, `Room.java`, `StandardRoom.java`, `DeluxeRoom.java`, `SuiteRoom.java`, `RoomType.java`, `RoomFactory.java` |
| **Booking & Guests** | `DateRange.java`, `Guest.java`, `Staff.java`, `Reservation.java`, `ReservationStatus.java` |
| **Billing & Payments** | `Invoice.java`, `PaymentMethod.java`, `CashPayment.java`, `CardPayment.java`, `UpiPayment.java`, `PaymentFactory.java` |
| **Custom Exceptions** | `StayEaseException.java`, `InvalidDateRangeException.java`, `RoomNotAvailableException.java`, `InvalidBookingStateException.java`, `EntityNotFoundException.java` |
| **Persistence & Docs** | `FileStorageService.java`, `schema.sql`, `readme.md` |
