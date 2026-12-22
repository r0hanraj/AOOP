# Case Study 1 (CO-3 / M4): Smart Navigation System
**Course:** Advanced Object-Oriented Programming with Java | **A.Y.:** 2026–27  
**Student:** B. Rohan (2520030319)  
**Module Focus:** Change Blast Radius, Coupling & Cohesion, Dependency Inversion (Ports & Adapters), Composition Root & Law of Demeter

---

## 1. Overview
In the original design, a single monolithic `NavigationManager` class handled GPS communication, SQL persistence, route calculations, and delivery notifications. Swapping the GPS provider or introducing a new routing algorithm caused changes across multiple classes and modules.

This project refactors the system into a **Hexagonal (Ports & Adapters)** architecture in pure **Java 17+** where dependencies point inward toward domain-owned ports, concrete wiring is isolated in a single **Composition Root**, domain entities obey the **Law of Demeter**, and core logic runs without external hardware or database adapters.

---

## 2. How to Compile and Run
Requires **Java 17 or newer** (no external libraries). Open PowerShell or WSL inside this folder:

```bash
javac *.java
java Main
```

`Main.java` runs two flows: (1) production wiring through `NavigationCompositionRoot` using simulated Garmin GPS, SQL DB, and SMS adapters, and (2) `DeleteInfrastructureTest`, executing core routing, tracking, and arrival alerts using only in-memory test doubles.

---

## 3. Tech Stack & Java Features Used
- **Java 17+ `record` classes:** Immutable domain value objects (`Coordinates`, `Waypoint`, `RouteLeg`).
- **Interface-driven Dependency Inversion:** Domain ports (`GpsPort`, `RouteRepositoryPort`, `NotificationPort`, `RoutingStrategyPort`) injected through constructor injection.
- **Streams & Comparators:** Nearest-neighbor route selection in `ShortestPathStrategy`.
- **Test Doubles (Stub, Fake, Spy):** Pure in-memory implementations (`InMemoryGpsStub`, `InMemoryRouteRepository`, `RecordingNotificationSpy`) requiring zero external libraries.
- **Pure Standard Library:** `java.lang.Math` (Haversine distance), `java.util` collections (`List`, `ArrayList`, `HashMap`, `Optional`).

---

## 4. CO-3 Topic Mapping (Problem → Concept → Java Implementation)
| Scenario Problem / Question | CO-3 Topic Mapped | Java Files / Docs | How It Is Applied |
|---|---|---|---|
| Changing GPS or routing affects many classes across layers | Change blast radius, coupling types & cohesion (LCOM) | `Case_Study_1_CO3_Solution.pdf` | Evaluates the legacy `NavigationManager` using 4 blast-radius parameters (affected classes, dependency depth, dependent modules, estimated modification effort) and demonstrates low cohesion via a method–field relationship matrix. |
| Business logic directly depends on GPS SDK, SQL driver & SMS gateway | Dependency Inversion Principle (Ports & Adapters) | **Ports:** `GpsPort.java`, `RouteRepositoryPort.java`, `NotificationPort.java`, `RoutingStrategyPort.java`<br>**Adapters:** `HardwareGpsAdapter.java`, `SqlRouteRepositoryAdapter.java`, `SmsNotificationAdapter.java` | Domain owns the port interfaces; outer adapters implement them so source dependencies point inward and `NavigationService.java` has zero infrastructure imports. |
| Adding or swapping route calculation algorithms | Strategy Pattern & decoupled orchestration | `ShortestPathStrategy.java`, `EcoRouteStrategy.java`, `NavigationService.java` | Both strategies implement `RoutingStrategyPort` and plug into `NavigationService` without editing core dispatch/tracking logic. |
| Need one wiring boundary & proof that domain works without infra | Composition Root & Delete-the-Infrastructure test | `NavigationCompositionRoot.java`, `DeleteInfrastructureTest.java`, `InMemoryGpsStub.java`, `InMemoryRouteRepository.java`, `RecordingNotificationSpy.java` | `NavigationCompositionRoot` is the single place wiring concrete adapters; `DeleteInfrastructureTest` proves the domain compiles and runs route planning, distance tracking, and arrival alerts using pure in-memory fakes even without hardware/DB adapters. |
| Deep getter chains across `Delivery → Route → RouteLeg → Waypoint → Coordinates` | Law of Demeter ("Tell, Don't Ask") | `Delivery.java`, `Route.java`, `RouteLeg.java`, `Waypoint.java`, `Coordinates.java` | Replaces object-chaining train wrecks with direct domain queries such as `delivery.remainingDistanceToNextStopKm(livePos)` and `delivery.nextStopName()`, shielding callers from internal route representation changes. |

---

## 5. Files in This Folder (21 Java Files + Docs)
| Layer | Files |
|---|---|
| **Pure Domain Model** | `Coordinates.java`, `Waypoint.java`, `RouteLeg.java`, `Route.java`, `Delivery.java` |
| **Domain Ports (Interfaces)** | `GpsPort.java`, `RouteRepositoryPort.java`, `NotificationPort.java`, `RoutingStrategyPort.java` |
| **Domain Logic & Strategies** | `ShortestPathStrategy.java`, `EcoRouteStrategy.java`, `NavigationService.java` |
| **Infrastructure Adapters** | `HardwareGpsAdapter.java`, `SqlRouteRepositoryAdapter.java`, `SmsNotificationAdapter.java` |
| **In-Memory Fakes & Infra Test** | `InMemoryGpsStub.java`, `InMemoryRouteRepository.java`, `RecordingNotificationSpy.java`, `DeleteInfrastructureTest.java` |
| **Composition Root & Entry** | `NavigationCompositionRoot.java`, `Main.java` |
| **Documentation** | `readme.md`, `Case_Study_1_CO3_Solution.pdf` |
