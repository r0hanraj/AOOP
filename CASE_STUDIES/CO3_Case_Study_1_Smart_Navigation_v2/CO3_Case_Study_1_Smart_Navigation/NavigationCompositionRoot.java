/**
 * Composition Root: The ONLY place in the application that knows about concrete
 * infrastructure adapters and wires them into the domain service.
 */
public final class NavigationCompositionRoot {
    private NavigationCompositionRoot() {}

    public static NavigationService createProductionService() {
        GpsPort gps = new HardwareGpsAdapter("Garmin-Fleet-SDK");
        RouteRepositoryPort repo = new SqlRouteRepositoryAdapter();
        NotificationPort notifier = new SmsNotificationAdapter();
        RoutingStrategyPort strategy = new ShortestPathStrategy();
        return new NavigationService(gps, repo, notifier, strategy);
    }
}
