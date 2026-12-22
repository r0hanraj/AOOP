import java.util.*;

/**
 * Infrastructure Adapter: Simulates SQL database persistence behind RouteRepositoryPort.
 */
public class SqlRouteRepositoryAdapter implements RouteRepositoryPort {
    private final Map<String, Route> simulatedSqlTable = new HashMap<>();

    @Override
    public void save(Route route) {
        System.out.println("  [INFRA: SQL DB] INSERT INTO routes VALUES ('" + route.routeId() + "', " + route.totalDistanceKm() + " km)");
        simulatedSqlTable.put(route.routeId(), route);
    }

    @Override
    public Optional<Route> findById(String routeId) {
        return Optional.ofNullable(simulatedSqlTable.get(routeId));
    }
}
