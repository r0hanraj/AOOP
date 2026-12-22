import java.time.Instant;
import java.util.*;

/**
 * Implementation 3: Least-Used (Wear-Balancing) Strategy.
 * Allocates the free compatible spot with the lowest historical allocation count
 * to distribute traffic and sensor wear evenly across the parking lot.
 */
public class LeastUsedSpotAllocator implements SpotAllocator {
    private final List<ParkingSpot> spots;
    private final Map<String, ParkingSpot> spotsById = new HashMap<>();
    private final Set<String> activePlates = new HashSet<>();
    private int ticketCounter = 0;

    public LeastUsedSpotAllocator(List<ParkingSpot> initialSpots) {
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

    @Override
    public synchronized Optional<AllocationTicket> allocate(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle must not be null.");
        }
        if (activePlates.contains(vehicle.plateNumber())) {
            throw new IllegalStateException("Vehicle already parked: " + vehicle.plateNumber());
        }

        ParkingSpot leastUsed = spots.stream()
                .filter(s -> !s.isOccupied() && s.isCompatibleWith(vehicle))
                .min(Comparator.comparingInt(ParkingSpot::getAllocationCount)
                        .thenComparing(ParkingSpot::getSpotId))
                .orElse(null);

        if (leastUsed == null) {
            return Optional.empty();
        }
        leastUsed.occupy(vehicle.plateNumber());
        activePlates.add(vehicle.plateNumber());
        String ticketId = "LU-" + (++ticketCounter);
        return Optional.of(new AllocationTicket(
                ticketId, leastUsed.getSpotId(), vehicle.plateNumber(),
                leastUsed.getRestriction(), Instant.now()));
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
