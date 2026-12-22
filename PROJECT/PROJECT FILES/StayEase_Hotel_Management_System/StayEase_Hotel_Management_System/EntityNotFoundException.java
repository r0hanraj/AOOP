/**
 * Thrown when a requested Room, Guest, Staff, or Reservation ID does not exist.
 */
public class EntityNotFoundException extends StayEaseException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
