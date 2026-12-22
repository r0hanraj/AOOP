/**
 * Factory Design Pattern for creating concrete Room instances.
 * Decouples callers from subclass constructors and makes adding new room types easy.
 */
public final class RoomFactory {
    private RoomFactory() {}

    public static Room createRoom(RoomType type, String roomNumber, double baseRatePerNight, boolean underMaintenance) {
        if (type == null) {
            throw new StayEaseException("RoomType must not be null.");
        }
        return switch (type) {
            case STANDARD -> new StandardRoom(roomNumber, baseRatePerNight, underMaintenance);
            case DELUXE -> new DeluxeRoom(roomNumber, baseRatePerNight, underMaintenance);
            case SUITE -> new SuiteRoom(roomNumber, baseRatePerNight, underMaintenance);
        };
    }
}
