import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Self-enforcing Value Object for Email Addresses.
 * - Rejects null, blank, or syntactically invalid addresses.
 * - Normalizes to trimmed lowercase so "User@Example.com" and "user@example.com"
 *   are always equal, preventing case-variant duplicate accounts.
 */
public final class EmailAddress {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$"
    );

    private final String normalizedValue;

    private EmailAddress(String normalizedValue) {
        this.normalizedValue = normalizedValue;
    }

    public static EmailAddress of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Email address must not be null or blank.");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + raw);
        }
        return new EmailAddress(normalized);
    }

    public String value() {
        return normalizedValue;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof EmailAddress other && normalizedValue.equals(other.normalizedValue));
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizedValue);
    }

    @Override
    public String toString() {
        return normalizedValue;
    }
}
