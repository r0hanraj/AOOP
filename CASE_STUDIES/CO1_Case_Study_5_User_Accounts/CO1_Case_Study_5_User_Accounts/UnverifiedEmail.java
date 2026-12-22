import java.util.Objects;

/**
 * Represents an email address awaiting verification with an active (or expired) VerificationToken.
 */
public record UnverifiedEmail(EmailAddress email, VerificationToken token) implements EmailVerificationState {
    public UnverifiedEmail {
        Objects.requireNonNull(email, "Email must not be null.");
        Objects.requireNonNull(token, "VerificationToken must not be null.");
    }

    @Override
    public boolean isVerified() {
        return false;
    }
}
