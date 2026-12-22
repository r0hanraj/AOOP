import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;

/**
 * Immutable Value Object representing a time-limited email verification token.
 */
public final class VerificationToken {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    public static final Duration DEFAULT_TTL = Duration.ofHours(24);

    private final String tokenValue;
    private final Instant expiresAt;

    private VerificationToken(String tokenValue, Instant expiresAt) {
        if (tokenValue == null || tokenValue.isBlank()) {
            throw new IllegalArgumentException("Token value must not be blank.");
        }
        this.tokenValue = tokenValue;
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt must not be null.");
    }

    public static VerificationToken issueAt(Instant now, Duration ttl) {
        Objects.requireNonNull(now, "now must not be null.");
        Objects.requireNonNull(ttl, "ttl must not be null.");
        if (ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("Token TTL must be positive.");
        }
        byte[] bytes = new byte[24];
        SECURE_RANDOM.nextBytes(bytes);
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new VerificationToken(encoded, now.plus(ttl));
    }

    public String value() { return tokenValue; }
    public Instant expiresAt() { return expiresAt; }

    public boolean isExpired(Instant now) {
        Objects.requireNonNull(now, "now must not be null.");
        return !now.isBefore(expiresAt);
    }

    public boolean matches(String candidate) {
        return candidate != null && tokenValue.equals(candidate);
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof VerificationToken other
                && tokenValue.equals(other.tokenValue) && expiresAt.equals(other.expiresAt));
    }

    @Override
    public int hashCode() {
        return Objects.hash(tokenValue, expiresAt);
    }
}
