/**
 * Base runtime exception for all StayEase domain and validation errors.
 */
public class StayEaseException extends RuntimeException {
    public StayEaseException(String message) {
        super(message);
    }
}
