/**
 * Concrete Room subclass: Luxury Suite Room.
 * Tariff = ((baseRate + INR 1200 lounge/concierge fee) * nights) + 18% Luxury GST.
 */
public class SuiteRoom extends Room {
    private static final double LUXURY_SERVICE_FEE_PER_NIGHT = 1200.0;
    private static final double GST_RATE = 18.0;

    public SuiteRoom(String roomNumber, double baseRatePerNight, boolean underMaintenance) {
        super(roomNumber, RoomType.SUITE, baseRatePerNight, underMaintenance);
    }

    @Override
    public double calculateTariff(int nights) {
        if (nights < 1) {
            throw new StayEaseException("Number of nights must be >= 1.");
        }
        double subtotal = (getBaseRatePerNight() + LUXURY_SERVICE_FEE_PER_NIGHT) * nights;
        return Math.round(subtotal * (1.0 + GST_RATE / 100.0) * 100.0) / 100.0;
    }

    @Override
    public String getAmenities() {
        return "Living Lounge, Jacuzzi, 24x7 Butler, Airport Pickup, All-Inclusive Wi-Fi";
    }

    @Override
    public double getTaxRatePercent() {
        return GST_RATE;
    }
}
