/**
 * Domain Port (Driven): Abstracts GPS telemetry so domain code never depends on hardware SDKs.
 */
public interface GpsPort {
    Coordinates currentPosition(String vehicleId);
}
