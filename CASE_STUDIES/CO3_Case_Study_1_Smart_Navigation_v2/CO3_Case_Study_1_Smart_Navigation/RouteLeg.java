import java.util.Objects;

/**
 * Immutable segment between two consecutive waypoints on a route.
 */
public record RouteLeg(Waypoint origin, Waypoint destination) {
    public RouteLeg {
        Objects.requireNonNull(origin, "Origin waypoint required.");
        Objects.requireNonNull(destination, "Destination waypoint required.");
    }

    public double distanceKm() {
        return origin.distanceKmTo(destination);
    }

    public String destinationName() {
        return destination.name();
    }

    public double remainingDistanceFrom(Coordinates currentLocation) {
        return destination.distanceKmFrom(currentLocation);
    }
}
