import java.util.Objects;

/**
 * Immutable value object representing a vehicle requesting a parking spot.
 */
public record Vehicle(String plateNumber, VehicleType type, boolean facultyPermit) {
    public Vehicle {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("Plate number must not be null or blank.");
        }
        Objects.requireNonNull(type, "Vehicle type must not be null.");
        plateNumber = plateNumber.trim().toUpperCase();
    }
}
