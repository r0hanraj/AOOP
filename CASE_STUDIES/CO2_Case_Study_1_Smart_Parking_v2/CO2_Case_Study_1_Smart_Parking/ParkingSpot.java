import java.util.Objects;

/**
 * Represents a single physical parking spot in the university parking lot.
 */
public final class ParkingSpot {
    private final String spotId;
    private final int zonePriority; // lower number = closer / higher priority
    private final ZoneRestriction restriction;
    private boolean occupied;
    private String occupiedByPlate;
    private int allocationCount;

    public ParkingSpot(String spotId, int zonePriority, ZoneRestriction restriction) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Spot ID must not be null or blank.");
        }
        if (zonePriority < 1) {
            throw new IllegalArgumentException("Zone priority must be >= 1.");
        }
        this.spotId = spotId.trim();
        this.zonePriority = zonePriority;
        this.restriction = Objects.requireNonNull(restriction, "Restriction must not be null.");
        this.occupied = false;
        this.occupiedByPlate = null;
        this.allocationCount = 0;
    }

    public String getSpotId() { return spotId; }
    public int getZonePriority() { return zonePriority; }
    public ZoneRestriction getRestriction() { return restriction; }
    public boolean isOccupied() { return occupied; }
    public String getOccupiedByPlate() { return occupiedByPlate; }
    public int getAllocationCount() { return allocationCount; }

    /**
     * Checks whether the given vehicle satisfies this spot's restriction rules.
     */
    public boolean isCompatibleWith(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "Vehicle must not be null.");
        return switch (restriction) {
            case GENERAL -> vehicle.type() == VehicleType.CAR || vehicle.type() == VehicleType.EV;
            case EV_ONLY -> vehicle.type() == VehicleType.EV;
            case ACCESSIBLE_ONLY -> vehicle.type() == VehicleType.ACCESSIBLE;
            case TWO_WHEELER_ONLY -> vehicle.type() == VehicleType.BIKE;
            case FACULTY_ONLY -> vehicle.facultyPermit()
                    && (vehicle.type() == VehicleType.CAR || vehicle.type() == VehicleType.EV);
        };
    }

    void occupy(String plate) {
        this.occupied = true;
        this.occupiedByPlate = plate;
        this.allocationCount++;
    }

    void vacate() {
        this.occupied = false;
        this.occupiedByPlate = null;
    }
}
