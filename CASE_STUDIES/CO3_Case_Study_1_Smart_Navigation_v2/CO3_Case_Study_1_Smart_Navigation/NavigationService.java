import java.util.List;
import java.util.Objects;

/**
 * Pure Domain Service (Application Core).
 * Notice: ZERO imports from any GPS SDK, SQL driver, or SMS gateway.
 * All dependencies point INWARD toward domain ports via constructor injection.
 */
public final class NavigationService {
    private final GpsPort gpsPort;
    private final RouteRepositoryPort routeRepository;
    private final NotificationPort notificationPort;
    private final RoutingStrategyPort routingStrategy;

    public NavigationService(
            GpsPort gpsPort,
            RouteRepositoryPort routeRepository,
            NotificationPort notificationPort,
            RoutingStrategyPort routingStrategy
    ) {
        this.gpsPort = Objects.requireNonNull(gpsPort, "gpsPort required");
        this.routeRepository = Objects.requireNonNull(routeRepository, "routeRepository required");
        this.notificationPort = Objects.requireNonNull(notificationPort, "notificationPort required");
        this.routingStrategy = Objects.requireNonNull(routingStrategy, "routingStrategy required");
    }

    public Delivery startDelivery(
            String deliveryId,
            String recipientContact,
            Waypoint hub,
            List<Waypoint> stops
    ) {
        Route route = routingStrategy.planRoute("RT-" + deliveryId, hub, stops);
        routeRepository.save(route);
        Delivery delivery = new Delivery(deliveryId, recipientContact, route);
        notificationPort.send(
                recipientContact,
                "Delivery " + deliveryId + " dispatched via " + routingStrategy.strategyName()
                        + ". Total distance: " + delivery.plannedTotalDistanceKm() + " km."
        );
        return delivery;
    }

    public String trackProgress(String vehicleId, Delivery delivery) {
        Coordinates livePos = gpsPort.currentPosition(vehicleId);
        // Law of Demeter: ask Delivery directly instead of chaining getters
        double remainingKm = delivery.remainingDistanceToNextStopKm(livePos);
        String nextStop = delivery.nextStopName();
        String status = String.format(
                "Delivery %s -> Next Stop: %s (%.2f km remaining)",
                delivery.deliveryId(), nextStop, remainingKm
        );
        if (remainingKm <= 2.0) {
            notificationPort.send(
                    delivery.recipientContact(),
                    "Driver is arriving at " + nextStop + " (" + remainingKm + " km away)."
            );
        }
        return status;
    }
}
