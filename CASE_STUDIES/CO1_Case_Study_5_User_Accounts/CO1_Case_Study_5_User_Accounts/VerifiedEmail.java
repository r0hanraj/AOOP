import java.time.Instant;
import java.util.Objects;

/**
 * Represents a verified email address guaranteed to carry a non-null verifiedAt timestamp.
 */
public record VerifiedEmail(EmailAddress email, Instant verifiedAt) implements EmailVerificationState {
    public VerifiedEmail {
        Objects.requireNonNull(email, "Email must not be null.");
        Objects.requireNonNull(verifiedAt, "verifiedAt timestamp must not be null.");
    }

    @Override
    public boolean isVerified() {
        return true;
    }
}
