import java.util.*;

/**
 * Domain Strategy: Greedy nearest-neighbor shortest-path waypoint ordering.
 */
public class ShortestPathStrategy implements RoutingStrategyPort {
    @Override
    public String strategyName() { return "SHORTEST_PATH"; }

    @Override
    public Route planRoute(String routeId, Waypoint origin, List<Waypoint> stops) {
        Objects.requireNonNull(origin, "origin required");
        if (stops == null || stops.isEmpty()) {
            throw new IllegalArgumentException("At least one stop is required.");
        }
        List<Waypoint> remaining = new ArrayList<>(stops);
        List<RouteLeg> legs = new ArrayList<>();
        Waypoint current = origin;

        while (!remaining.isEmpty()) {
            Waypoint finalCurrent = current;
            Waypoint nearest = remaining.stream()
                    .min(Comparator.comparingDouble(finalCurrent::distanceKmTo))
                    .orElseThrow();
            legs.add(new RouteLeg(current, nearest));
            remaining.remove(nearest);
            current = nearest;
        }
        return new Route(routeId, legs);
    }
}
