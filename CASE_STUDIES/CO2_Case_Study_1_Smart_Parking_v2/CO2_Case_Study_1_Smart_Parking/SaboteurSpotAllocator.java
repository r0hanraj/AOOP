import java.time.Instant;
import java.util.*;

/**
 * Intentionally defective "Saboteur" implementation used to prove that
 * SpotAllocatorContractTest catches contract violations:
 *   1. Ignores ZoneRestriction compatibility (violates INV-3).
 *   2. Allows duplicate allocation of the same vehicle (violates Clause 4 / INV-2).
 *   3. Returns null instead of Optional.empty() when full (violates Postcondition 1).
 *   4. Fails to decrement occupied count accurately on release (violates INV-1).
 */
public class SaboteurSpotAllocator implements SpotAllocator {
    private final List<ParkingSpot> spots;
    private int fakeOccupied = 0;

    public SaboteurSpotAllocator(List<ParkingSpot> initialSpots) {
        this.spots = new ArrayList<>(initialSpots);
    }

    @Override
    public Optional<AllocationTicket> allocate(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle is null");
        }
        // BUG 1: Never checks if vehicle is already parked (violates Clause 4 & INV-2)
        for (ParkingSpot spot : spots) {
            // BUG 2: Ignores spot.isCompatibleWith(vehicle) (violates INV-3)
            if (!spot.isOccupied()) {
                spot.occupy(vehicle.plateNumber());
                fakeOccupied++;
                return Optional.of(new AllocationTicket(
                        "SAB-" + fakeOccupied, spot.getSpotId(),
                        vehicle.plateNumber(), spot.getRestriction(), Instant.now()));
            }
        }
        // BUG 3: Returns null instead of Optional.empty() (violates Postcondition 1)
        return null;
    }

    @Override
    public boolean release(String spotId) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Blank spotId");
        }
        // BUG 4: Vacates spot but forgets to decrement fakeOccupied (violates INV-1)
        for (ParkingSpot spot : spots) {
            if (spot.getSpotId().equals(spotId) && spot.isOccupied()) {
                spot.vacate();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isVehicleParked(String plateNumber) {
        return spots.stream().anyMatch(s -> s.isOccupied() && plateNumber.equals(s.getOccupiedByPlate()));
    }

    @Override
    public int totalSpots() { return spots.size(); }

    @Override
    public int occupiedSpots() { return fakeOccupied; }

    @Override
    public int availableSpots() { return spots.size() - fakeOccupied; }
}
