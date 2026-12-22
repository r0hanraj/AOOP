/**
 * Thrown when a requested room has an overlapping reservation or is under maintenance.
 */
public class RoomNotAvailableException extends StayEaseException {
    public RoomNotAvailableException(String message) {
        super(message);
    }
}
