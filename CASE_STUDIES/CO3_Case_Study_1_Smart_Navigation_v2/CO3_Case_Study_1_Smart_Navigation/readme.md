# Case Study 1 (CO3 / M4): Smart Navigation System
### Measuring Blast Radius, Dependency Inversion (Ports & Adapters), Composition Root & Law of Demeter

## 1. Overview
The legacy Smart Navigation System placed GPS hardware calls, SQL database persistence, route calculations, and delivery notifications inside a single monolithic `NavigationManager` class. Any change to the GPS provider or routing algorithm triggered a wide blast radius across the codebase.

This project refactors the system into a clean **Hexagonal (Ports & Adapters)** architecture where all dependencies point **inward**, wiring is isolated in a **Composition Root**, and domain objects obey the **Law of Demeter**.

## 2. How to Run
Requires Java 17 or newer. Open a terminal inside this folder:

    javac *.java
    java Main

## 3. Files in This Folder
| Layer | Files |
|---|---|
| Domain Model (Pure) | `Coordinates.java`, `Waypoint.java`, `RouteLeg.java`, `Route.java`, `Delivery.java` |
| Domain Ports (Interfaces) | `GpsPort.java`, `RouteRepositoryPort.java`, `NotificationPort.java`, `RoutingStrategyPort.java` |
| Domain Logic (Pure) | `ShortestPathStrategy.java`, `EcoRouteStrategy.java`, `NavigationService.java` |
| Infrastructure Adapters | `HardwareGpsAdapter.java`, `SqlRouteRepositoryAdapter.java`, `SmsNotificationAdapter.java` |
| In-Memory Fakes & Tests | `InMemoryGpsStub.java`, `InMemoryRouteRepository.java`, `RecordingNotificationSpy.java`, `DeleteInfrastructureTest.java` |
| Composition Root & Entry | `NavigationCompositionRoot.java`, `Main.java` |
| Documentation & Solution | `readme.md`, `Case_Study_1_CO3_Solution.pdf` |

## 4. Key Architectural Highlights
- **Dependency Inversion:** `NavigationService` depends only on `GpsPort`, `RouteRepositoryPort`, `NotificationPort`, and `RoutingStrategyPort`. Infrastructure adapters implement those ports.
- **Delete-the-Infrastructure Test:** `DeleteInfrastructureTest` proves the domain compiles and runs all business logic with zero GPS hardware, SQL driver, or SMS gateway classes.
- **Law of Demeter:** `NavigationService` calls `delivery.remainingDistanceToNextStopKm(livePos)` instead of chaining `delivery.getRoute().getCurrentLeg().getDestination().getCoordinates().distanceKmTo(...)`.
