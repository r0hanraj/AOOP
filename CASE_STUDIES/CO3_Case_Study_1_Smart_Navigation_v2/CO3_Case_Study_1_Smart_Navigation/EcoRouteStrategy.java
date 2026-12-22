import java.util.*;

/**
 * Domain Strategy: Preserves fixed eco-corridor waypoint order to minimize braking/detours.
 */
public class EcoRouteStrategy implements RoutingStrategyPort {
    @Override
    public String strategyName() { return "ECO_CORRIDOR"; }

    @Override
    public Route planRoute(String routeId, Waypoint origin, List<Waypoint> stops) {
        Objects.requireNonNull(origin, "origin required");
        if (stops == null || stops.isEmpty()) {
            throw new IllegalArgumentException("At least one stop is required.");
        }
        List<RouteLeg> legs = new ArrayList<>();
        Waypoint current = origin;
        for (Waypoint next : stops) {
            legs.add(new RouteLeg(current, next));
            current = next;
        }
        return new Route(routeId, legs);
    }
}
