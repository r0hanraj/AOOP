import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1. Run Production Wiring via Composition Root
        System.out.println("====================================================");
        System.out.println("Production Run via NavigationCompositionRoot");
        System.out.println("====================================================");
        NavigationService service = NavigationCompositionRoot.createProductionService();

        Waypoint hub = new Waypoint("HUB-1", "Hyderabad Central Hub", new Coordinates(17.5449, 78.3812));
        Waypoint stop1 = new Waypoint("ST-1", "Gachibowli Tech Park", new Coordinates(17.4401, 78.3489));
        Waypoint stop2 = new Waypoint("ST-2", "Miyapur Depot", new Coordinates(17.4968, 78.3596));

        Delivery delivery = service.startDelivery("DEL-101", "+91-98765-43210", hub, List.of(stop1, stop2));
        System.out.println("  " + service.trackProgress("VAN-42", delivery));
        System.out.println();

        // 2. Run Delete-the-Infrastructure Test (pure domain without GPS/SQL/SMS)
        DeleteInfrastructureTest.run();
    }
}
