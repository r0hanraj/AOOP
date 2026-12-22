/**
 * Thrown when check-in/check-out dates are invalid (e.g., check-out <= check-in).
 */
public class InvalidDateRangeException extends StayEaseException {
    public InvalidDateRangeException(String message) {
        super(message);
    }
}
