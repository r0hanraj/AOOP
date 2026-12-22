import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Self-enforcing Value Object for Phone Numbers.
 * Strips formatting noise (spaces, hyphens, parentheses) and normalizes to strict E.164 format
 * (e.g., "+919876543210"), preventing inconsistent phone formats across the system.
 */
public final class PhoneNumber {
    private static final Pattern E164_PATTERN = Pattern.compile("^\+[1-9]\d{7,14}$");

    private final String e164Value;

    private PhoneNumber(String e164Value) {
        this.e164Value = e164Value;
    }

    public static PhoneNumber of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Phone number must not be null or blank.");
        }
        String cleaned = raw.trim().replaceAll("[\s\-()]", "");
        if (!E164_PATTERN.matcher(cleaned).matches()) {
            throw new IllegalArgumentException(
                    "Phone number must be valid E.164 format (e.g., +919876543210), got: " + raw);
        }
        return new PhoneNumber(cleaned);
    }

    public String value() {
        return e164Value;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof PhoneNumber other && e164Value.equals(other.e164Value));
    }

    @Override
    public int hashCode() {
        return Objects.hash(e164Value);
    }

    @Override
    public String toString() {
        return e164Value;
    }
}
