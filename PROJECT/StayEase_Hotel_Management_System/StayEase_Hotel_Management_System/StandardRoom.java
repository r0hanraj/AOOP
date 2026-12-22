/**
 * Concrete Room subclass: Standard Room.
 * Tariff = (baseRate * nights) + 12% GST.
 */
public class StandardRoom extends Room {
    private static final double GST_RATE = 12.0;

    public StandardRoom(String roomNumber, double baseRatePerNight, boolean underMaintenance) {
        super(roomNumber, RoomType.STANDARD, baseRatePerNight, underMaintenance);
    }

    @Override
    public double calculateTariff(int nights) {
        if (nights < 1) {
            throw new StayEaseException("Number of nights must be >= 1.");
        }
        double subtotal = getBaseRatePerNight() * nights;
        return Math.round(subtotal * (1.0 + GST_RATE / 100.0) * 100.0) / 100.0;
    }

    @Override
    public String getAmenities() {
        return "Queen Bed, Wi-Fi, AC, Smart TV";
    }

    @Override
    public double getTaxRatePercent() {
        return GST_RATE;
    }
}
