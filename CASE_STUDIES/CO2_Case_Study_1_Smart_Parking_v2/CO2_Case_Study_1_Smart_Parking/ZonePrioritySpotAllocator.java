import java.time.Instant;
import java.util.*;

/**
 * Implementation 2: Zone-Priority Strategy.
 * Prefers dedicated restriction zones first (e.g., EV -> EV_ONLY before GENERAL),
 * then breaks ties by lowest zonePriority (closest to campus entrance).
 */
public class ZonePrioritySpotAllocator implements SpotAllocator {
    private final List<ParkingSpot> spots;
    private final Map<String, ParkingSpot> spotsById = new HashMap<>();
    private final Set<String> activePlates = new HashSet<>();
    private int ticketCounter = 0;

    public ZonePrioritySpotAllocator(List<ParkingSpot> initialSpots) {
        Objects.requireNonNull(initialSpots, "initialSpots must not be null.");
        this.spots = new ArrayList<>();
        for (ParkingSpot s : initialSpots) {
            Objects.requireNonNull(s, "Spot element must not be null.");
            if (spotsById.containsKey(s.getSpotId())) {
                throw new IllegalArgumentException("Duplicate spot ID: " + s.getSpotId());
            }
            this.spots.add(s);
            this.spotsById.put(s.getSpotId(), s);
        }
    }

    private int specificityScore(ParkingSpot spot, Vehicle vehicle) {
        if (vehicle.type() == VehicleType.EV && spot.getRestriction() == ZoneRestriction.EV_ONLY) return 0;
        if (vehicle.facultyPermit() && spot.getRestriction() == ZoneRestriction.FACULTY_ONLY) return 0;
        if (spot.getRestriction() != ZoneRestriction.GENERAL) return 1;
        return 2;
    }

    @Override
    public synchronized Optional<AllocationTicket> allocate(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle must not be null.");
        }
        if (activePlates.contains(vehicle.plateNumber())) {
            throw new IllegalStateException("Vehicle already parked: " + vehicle.plateNumber());
        }

        ParkingSpot best = spots.stream()
                .filter(s -> !s.isOccupied() && s.isCompatibleWith(vehicle))
                .min(Comparator.comparingInt((ParkingSpot s) -> specificityScore(s, vehicle))
                        .thenComparingInt(ParkingSpot::getZonePriority)
                        .thenComparing(ParkingSpot::getSpotId))
                .orElse(null);

        if (best == null) {
            return Optional.empty();
        }
        best.occupy(vehicle.plateNumber());
        activePlates.add(vehicle.plateNumber());
        String ticketId = "ZP-" + (++ticketCounter);
        return Optional.of(new AllocationTicket(
                ticketId, best.getSpotId(), vehicle.plateNumber(),
                best.getRestriction(), Instant.now()));
    }

    @Override
    public synchronized boolean release(String spotId) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("spotId must not be null or blank.");
        }
        ParkingSpot spot = spotsById.get(spotId.trim());
        if (spot == null || !spot.isOccupied()) {
            return false;
        }
        activePlates.remove(spot.getOccupiedByPlate());
        spot.vacate();
        return true;
    }

    @Override
    public synchronized boolean isVehicleParked(String plateNumber) {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("plateNumber must not be null or blank.");
        }
        return activePlates.contains(plateNumber.trim().toUpperCase());
    }

    @Override
    public synchronized int totalSpots() { return spots.size(); }

    @Override
    public synchronized int occupiedSpots() { return activePlates.size(); }

    @Override
    public synchronized int availableSpots() { return spots.size() - activePlates.size(); }
}
