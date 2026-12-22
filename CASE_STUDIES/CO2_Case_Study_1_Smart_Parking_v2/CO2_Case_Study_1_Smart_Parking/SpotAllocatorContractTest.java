import java.util.*;
import java.util.function.Function;

/**
 * Reusable Design-by-Contract test suite.
 * Evaluates ANY SpotAllocator implementation without modifying a single test case.
 */
public class SpotAllocatorContractTest {

    public static List<ParkingSpot> sampleLot() {
        return List.of(
                new ParkingSpot("G-01", 2, ZoneRestriction.GENERAL),
                new ParkingSpot("E-01", 1, ZoneRestriction.EV_ONLY),
                new ParkingSpot("A-01", 1, ZoneRestriction.ACCESSIBLE_ONLY),
                new ParkingSpot("B-01", 3, ZoneRestriction.TWO_WHEELER_ONLY),
                new ParkingSpot("F-01", 1, ZoneRestriction.FACULTY_ONLY)
        );
    }

    public static void runAll(String implName, Function<List<ParkingSpot>, SpotAllocator> factory) {
        System.out.println("====================================================");
        System.out.println("Contract Test Suite -> " + implName);
        System.out.println("====================================================");
        int passed = 0;
        int failed = 0;

        Map<String, Runnable> tests = new LinkedHashMap<>();
        tests.put("1. Null vehicle rejected (Precondition / Clause 1)", () -> testNullVehicle(factory));
        tests.put("2. Capacity invariant on allocate & release (INV-1)", () -> testCapacityInvariant(factory));
        tests.put("3. Restriction compliance enforced (INV-3)", () -> testRestrictionCompliance(factory));
        tests.put("4. Duplicate vehicle allocation rejected (Clause 4 / INV-2)", () -> testDuplicateVehicleRejected(factory));
        tests.put("5. Never returns null when full (Postcondition 1)", () -> testNeverReturnsNullWhenFull(factory));
        tests.put("6. Idempotent release on unknown/free spot (Clause 6)", () -> testIdempotentRelease(factory));

        for (Map.Entry<String, Runnable> entry : tests.entrySet()) {
            try {
                entry.getValue().run();
                System.out.println("  [PASS] " + entry.getKey());
                passed++;
            } catch (AssertionError | RuntimeException ex) {
                System.out.println("  [FAIL] " + entry.getKey() + " -> " + ex.getMessage());
                failed++;
            }
        }
        System.out.printf("Result for %s: %d passed, %d failed%n%n", implName, passed, failed);
    }

    private static void assertInvariant(SpotAllocator a) {
        if (a.totalSpots() != a.availableSpots() + a.occupiedSpots()) {
            throw new AssertionError("INV-1 violated: total != available + occupied");
        }
        if (a.occupiedSpots() < 0 || a.occupiedSpots() > a.totalSpots()) {
            throw new AssertionError("INV-1 violated: occupied out of bounds");
        }
    }

    private static void testNullVehicle(Function<List<ParkingSpot>, SpotAllocator> factory) {
        SpotAllocator allocator = factory.apply(sampleLot());
        boolean threw = false;
        try {
            allocator.allocate(null);
        } catch (IllegalArgumentException | NullPointerException expected) {
            threw = true;
        }
        if (!threw) throw new AssertionError("Expected exception for null vehicle");
        assertInvariant(allocator);
    }

    private static void testCapacityInvariant(Function<List<ParkingSpot>, SpotAllocator> factory) {
        SpotAllocator allocator = factory.apply(sampleLot());
        int initialAvail = allocator.availableSpots();
        Vehicle car = new Vehicle("TS09AB1234", VehicleType.CAR, false);
        Optional<AllocationTicket> ticket = allocator.allocate(car);
        if (ticket == null || ticket.isEmpty()) throw new AssertionError("Expected allocation for CAR");
        assertInvariant(allocator);
        if (allocator.availableSpots() != initialAvail - 1) {
            throw new AssertionError("availableSpots did not decrement by 1");
        }
        boolean released = allocator.release(ticket.get().spotId());
        if (!released) throw new AssertionError("Expected release() to return true");
        assertInvariant(allocator);
        if (allocator.occupiedSpots() != 0) {
            throw new AssertionError("INV-1 violated after release: occupiedSpots=" + allocator.occupiedSpots());
        }
    }

    private static void testRestrictionCompliance(Function<List<ParkingSpot>, SpotAllocator> factory) {
        // Lot contains ONLY an EV_ONLY spot; a petrol CAR must NOT be allocated to it
        SpotAllocator allocator = factory.apply(List.of(new ParkingSpot("E-01", 1, ZoneRestriction.EV_ONLY)));
        Vehicle petrolCar = new Vehicle("TS09CD5678", VehicleType.CAR, false);
        Optional<AllocationTicket> result = allocator.allocate(petrolCar);
        if (result == null) {
            throw new AssertionError("Returned null instead of Optional.empty()");
        }
        if (result.isPresent()) {
            throw new AssertionError("INV-3 violated: petrol CAR allocated to " + result.get().spotRestriction());
        }
        assertInvariant(allocator);
    }

    private static void testDuplicateVehicleRejected(Function<List<ParkingSpot>, SpotAllocator> factory) {
        SpotAllocator allocator = factory.apply(List.of(
                new ParkingSpot("G-01", 1, ZoneRestriction.GENERAL),
                new ParkingSpot("G-02", 2, ZoneRestriction.GENERAL)
        ));
        Vehicle car = new Vehicle("TS09EF9999", VehicleType.CAR, false);
        allocator.allocate(car);
        boolean threw = false;
        try {
            allocator.allocate(car);
        } catch (IllegalStateException expected) {
            threw = true;
        }
        if (!threw) {
            throw new AssertionError("Clause 4 / INV-2 violated: same vehicle allocated twice!");
        }
        assertInvariant(allocator);
    }

    private static void testNeverReturnsNullWhenFull(Function<List<ParkingSpot>, SpotAllocator> factory) {
        SpotAllocator allocator = factory.apply(List.of(new ParkingSpot("B-01", 1, ZoneRestriction.TWO_WHEELER_ONLY)));
        allocator.allocate(new Vehicle("TS09BK1111", VehicleType.BIKE, false));
        Optional<AllocationTicket> second = allocator.allocate(new Vehicle("TS09BK2222", VehicleType.BIKE, false));
        if (second == null) {
            throw new AssertionError("Postcondition 1 violated: returned null instead of Optional.empty()");
        }
        if (second.isPresent()) {
            throw new AssertionError("Allocated a spot when lot was full");
        }
        assertInvariant(allocator);
    }

    private static void testIdempotentRelease(Function<List<ParkingSpot>, SpotAllocator> factory) {
        SpotAllocator allocator = factory.apply(sampleLot());
        if (allocator.release("UNKNOWN-99")) {
            throw new AssertionError("Releasing unknown spot must return false");
        }
        if (allocator.release("G-01")) {
            throw new AssertionError("Releasing already-free spot must return false");
        }
        assertInvariant(allocator);
    }
}
