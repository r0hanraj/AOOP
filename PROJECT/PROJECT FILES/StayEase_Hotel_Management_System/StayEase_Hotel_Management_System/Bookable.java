/**
 * Common booking contract implemented by hotel room abstractions.
 */
public interface Bookable {
    String getRoomNumber();
    RoomType getRoomType();
    double getBaseRatePerNight();
    boolean isUnderMaintenance();
    double calculateTariff(int nights);
}
