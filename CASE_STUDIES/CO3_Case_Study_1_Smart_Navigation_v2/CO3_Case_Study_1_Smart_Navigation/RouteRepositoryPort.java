import java.util.Optional;

/**
 * Domain Port (Driven): Abstracts route persistence so domain code never depends on SQL/JDBC.
 */
public interface RouteRepositoryPort {
    void save(Route route);
    Optional<Route> findById(String routeId);
}
