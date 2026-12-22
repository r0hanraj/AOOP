/**
 * Infrastructure Adapter: Translates external GPS hardware/provider SDK calls into GpsPort.
 * Swapping Garmin for Mapbox only replaces this adapter; domain code is untouched.
 */
public class HardwareGpsAdapter implements GpsPort {
    private final String providerName;

    public HardwareGpsAdapter(String providerName) {
        this.providerName = providerName;
    }

    @Override
    public Coordinates currentPosition(String vehicleId) {
        System.out.println("  [INFRA: " + providerName + " GPS] Polling satellite fix for " + vehicleId);
        // Simulated live coordinate in Hyderabad
        return new Coordinates(17.5400, 78.3850);
    }
}
