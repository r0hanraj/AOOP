import java.time.Instant;
import java.util.*;

/**
 * Implementation 1: First-Fit Strategy.
 * Scans spots in registration order and allocates the first free compatible spot.
 */
public class FirstFitSpotAllocator implements SpotAllocator {
    private final List<ParkingSpot> spots;
    private final Map<String, ParkingSpot> spotsById = new HashMap<>();
    private final Set<String> activePlates = new HashSet<>();
    private int ticketCounter = 0;

    public FirstFitSpotAllocator(List<ParkingSpot> initialSpots) {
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

        for (ParkingSpot spot : spots) {
            if (!spot.isOccupied() && spot.isCompatibleWith(vehicle)) {
                spot.occupy(vehicle.plateNumber());
                activePlates.add(vehicle.plateNumber());
                String ticketId = "FF-" + (++ticketCounter);
                return Optional.of(new AllocationTicket(
                        ticketId, spot.getSpotId(), vehicle.plateNumber(),
                        spot.getRestriction(), Instant.now()));
            }
        }
        return Optional.empty();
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
