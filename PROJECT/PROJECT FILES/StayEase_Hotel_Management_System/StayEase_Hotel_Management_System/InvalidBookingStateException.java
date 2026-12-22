/**
 * Thrown when an invalid lifecycle transition is attempted
 * (e.g., cancelling after check-in, or checking out before check-in).
 */
public class InvalidBookingStateException extends StayEaseException {
    public InvalidBookingStateException(String message) {
        super(message);
    }
}
