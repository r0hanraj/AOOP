import java.util.Objects;

/**
 * Immutable domain value object representing a named delivery stop or hub.
 */
public record Waypoint(String id, String name, Coordinates coordinates) {
    public Waypoint {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Waypoint id required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Waypoint name required.");
        Objects.requireNonNull(coordinates, "Coordinates required.");
    }

    public double distanceKmTo(Waypoint other) {
        Objects.requireNonNull(other, "Target waypoint required.");
        return this.coordinates.distanceKmTo(other.coordinates);
    }

    public double distanceKmFrom(Coordinates currentLocation) {
        return currentLocation.distanceKmTo(this.coordinates);
    }
}
