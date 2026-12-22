import java.util.List;

/**
 * Domain Port (Strategy): Allows swapping navigation algorithms without touching core orchestration.
 */
public interface RoutingStrategyPort {
    String strategyName();
    Route planRoute(String routeId, Waypoint origin, List<Waypoint> stops);
}
