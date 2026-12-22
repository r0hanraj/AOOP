/**
 * Concrete Room subclass: Deluxe Room.
 * Tariff = ((baseRate + INR 500 breakfast/amenity fee) * nights) + 12% GST.
 */
public class DeluxeRoom extends Room {
    private static final double AMENITY_FEE_PER_NIGHT = 500.0;
    private static final double GST_RATE = 12.0;

    public DeluxeRoom(String roomNumber, double baseRatePerNight, boolean underMaintenance) {
        super(roomNumber, RoomType.DELUXE, baseRatePerNight, underMaintenance);
    }

    @Override
    public double calculateTariff(int nights) {
        if (nights < 1) {
            throw new StayEaseException("Number of nights must be >= 1.");
        }
        double subtotal = (getBaseRatePerNight() + AMENITY_FEE_PER_NIGHT) * nights;
        return Math.round(subtotal * (1.0 + GST_RATE / 100.0) * 100.0) / 100.0;
    }

    @Override
    public String getAmenities() {
        return "King Bed, Balcony, Complimentary Breakfast, Mini-Bar, Wi-Fi";
    }

    @Override
    public double getTaxRatePercent() {
        return GST_RATE;
    }
}
