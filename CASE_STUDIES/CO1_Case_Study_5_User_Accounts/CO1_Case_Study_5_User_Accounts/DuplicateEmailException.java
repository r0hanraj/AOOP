/**
 * Thrown when registering or updating to an email address already owned by another account.
 */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(EmailAddress email) {
        super("Email address is already registered: " + email.value());
    }
}
