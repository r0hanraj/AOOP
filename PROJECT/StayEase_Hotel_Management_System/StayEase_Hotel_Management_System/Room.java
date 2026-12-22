/**
 * Abstract base class representing a hotel room.
 * Demonstrates Encapsulation (private validated fields) and Abstraction.
 * Subclasses (StandardRoom, DeluxeRoom, SuiteRoom) override calculateTariff() polymorphically.
 */
public abstract class Room implements Bookable {
    private final String roomNumber;
    private final RoomType roomType;
    private double baseRatePerNight;
    private boolean underMaintenance;

    protected Room(String roomNumber, RoomType roomType, double baseRatePerNight, boolean underMaintenance) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new StayEaseException("Room number must not be blank.");
        }
        if (roomType == null) {
            throw new StayEaseException("Room type must not be null.");
        }
        if (baseRatePerNight <= 0) {
            throw new StayEaseException("Base rate per night must be positive.");
        }
        this.roomNumber = roomNumber.trim().toUpperCase();
        this.roomType = roomType;
        this.baseRatePerNight = baseRatePerNight;
        this.underMaintenance = underMaintenance;
    }

    @Override
    public String getRoomNumber() {
        return roomNumber;
    }

    @Override
    public RoomType getRoomType() {
        return roomType;
    }

    @Override
    public double getBaseRatePerNight() {
        return baseRatePerNight;
    }

    public void setBaseRatePerNight(double newRate) {
        if (newRate <= 0) {
            throw new StayEaseException("Room rate must be greater than zero.");
        }
        this.baseRatePerNight = newRate;
    }

    @Override
    public boolean isUnderMaintenance() {
        return underMaintenance;
    }

    public void setUnderMaintenance(boolean underMaintenance) {
        this.underMaintenance = underMaintenance;
    }

    public abstract String getAmenities();

    public abstract double getTaxRatePercent();

    @Override
    public String toString() {
        return String.format("Room %-4s | %-8s | Rate: INR %8.2f/night | Status: %-11s | %s",
                roomNumber,
                roomType,
                baseRatePerNight,
                underMaintenance ? "MAINTENANCE" : "OPERATIONAL",
                getAmenities());
    }
}
