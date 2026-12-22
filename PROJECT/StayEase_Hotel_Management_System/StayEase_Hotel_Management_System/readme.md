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
- **3** — Run Automated End-to-End Demo (great for quick verification and viva demonstration)

---

## 3. Advanced OOP Concepts & Design Patterns Mapping

| Concept / Pattern | Where Implemented | Purpose |
|---|---|---|
| **Encapsulation** | `Room`, `Guest`, `Staff`, `Reservation`, `DateRange`, `Invoice` | Private fields with validation in constructors and setters |
| **Inheritance** | `StandardRoom`, `DeluxeRoom`, `SuiteRoom` extend `Room` | Shares common room state while specializing room categories |
| **Polymorphism** | `Room.calculateTariff(int nights)` & `PaymentMethod.processPayment(...)` | Each room type computes its own tariff/GST; each payment mode processes payments differently |
| **Abstraction** | Abstract class `Room`; Interfaces `Bookable`, `PaymentMethod` | Defines clean contracts decoupled from concrete implementations |
| **Exception Handling** | `StayEaseException`, `InvalidDateRangeException`, `RoomNotAvailableException`, `InvalidBookingStateException`, `EntityNotFoundException` | Rejects overlapping bookings, invalid dates, and illegal state transitions safely |
| **Collections Framework** | `HotelRegistry` (`LinkedHashMap`), `HotelService` (`List`, Streams) | Efficient lookup, filtering, and reporting |
| **Singleton Pattern** | `HotelRegistry.getInstance()` | Thread-safe central registry for hotel data |
| **Factory Pattern** | `RoomFactory`, `PaymentFactory` | Controlled object creation for rooms and payment processors |
| **File Persistence** | `FileStorageService` | Saves and reloads all records in `data/*.csv` |
