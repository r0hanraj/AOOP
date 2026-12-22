import java.util.*;

/**
 * Domain aggregate encapsulating an ordered sequence of RouteLegs.
 * Follows the Law of Demeter by exposing domain-level queries rather than
 * forcing callers to chain getters across internal objects.
 */
public final class Route {
    private final String routeId;
    private final List<RouteLeg> legs;
    private int currentLegIndex;

    public Route(String routeId, List<RouteLeg> legs) {
        if (routeId == null || routeId.isBlank()) {
            throw new IllegalArgumentException("routeId must not be blank.");
        }
        if (legs == null || legs.isEmpty()) {
            throw new IllegalArgumentException("Route must contain at least one leg.");
        }
        this.routeId = routeId;
        this.legs = List.copyOf(legs);
        this.currentLegIndex = 0;
    }

    public String routeId() { return routeId; }

    public int totalLegs() { return legs.size(); }

    public double totalDistanceKm() {
        double sum = 0.0;
        for (RouteLeg leg : legs) {
            sum += leg.distanceKm();
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public String currentDestinationName() {
        return legs.get(currentLegIndex).destinationName();
    }

    public double remainingDistanceOnCurrentLegKm(Coordinates currentPosition) {
        return legs.get(currentLegIndex).remainingDistanceFrom(currentPosition);
    }

    public boolean advanceToNextLeg() {
        if (currentLegIndex + 1 < legs.size()) {
            currentLegIndex++;
            return true;
        }
        return false;
    }

    public boolean isFinalLeg() {
        return currentLegIndex == legs.size() - 1;
    }
}
