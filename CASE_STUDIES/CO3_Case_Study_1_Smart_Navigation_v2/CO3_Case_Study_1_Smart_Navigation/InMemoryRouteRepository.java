import java.util.*;

/**
 * Pure in-memory RouteRepositoryPort fake for the Delete-the-Infrastructure test.
 */
public class InMemoryRouteRepository implements RouteRepositoryPort {
    private final Map<String, Route> store = new HashMap<>();

    @Override
    public void save(Route route) { store.put(route.routeId(), route); }

    @Override
    public Optional<Route> findById(String routeId) { return Optional.ofNullable(store.get(routeId)); }

    public int count() { return store.size(); }
}
