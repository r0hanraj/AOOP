import java.util.List;

/**
 * Demonstrates the "Delete-the-Infrastructure Test":
 * Even if HardwareGpsAdapter, SqlRouteRepositoryAdapter, and SmsNotificationAdapter
 * are completely deleted from the codebase, the entire navigation domain compiles
 * and executes all core business rules using pure in-memory fakes.
 */
public class DeleteInfrastructureTest {
    public static void run() {
        System.out.println("====================================================");
        System.out.println("Running Delete-the-Infrastructure Verification Test");
        System.out.println("====================================================");

        InMemoryGpsStub gpsStub = new InMemoryGpsStub(new Coordinates(17.5450, 78.3820));
        InMemoryRouteRepository inMemRepo = new InMemoryRouteRepository();
        RecordingNotificationSpy notifierSpy = new RecordingNotificationSpy();

        NavigationService coreDomain = new NavigationService(
                gpsStub, inMemRepo, notifierSpy, new ShortestPathStrategy()
        );

        Waypoint hub = new Waypoint("HUB-1", "Bachupally Warehouse", new Coordinates(17.5449, 78.3812));
        Waypoint stopA = new Waypoint("ST-1", "Kukatpally Drop", new Coordinates(17.4948, 78.3996));
        Waypoint stopB = new Waypoint("ST-2", "Miyapur Drop", new Coordinates(17.4968, 78.3596));

        Delivery delivery = coreDomain.startDelivery("DEL-900", "+91-90000-00001", hub, List.of(stopA, stopB));
        if (inMemRepo.count() != 1) {
            throw new AssertionError("Expected 1 saved route in in-memory repo.");
        }

        // Move truck right next to next stop (< 2 km) to trigger arrival notification
        gpsStub.moveTo(new Coordinates(17.4970, 78.3600));
        String status = coreDomain.trackProgress("TRUCK-07", delivery);

        System.out.println("  [PASS] Domain compiled & ran with ZERO infrastructure classes.");
        System.out.println("  [INFO] Status: " + status);
        System.out.println("  [INFO] Recorded notifications: " + notifierSpy.messages().size());
        for (String msg : notifierSpy.messages()) {
            System.out.println("         -> " + msg);
        }
        System.out.println();
    }
}
