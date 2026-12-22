import java.util.Objects;
import java.util.UUID;

/**
 * Immutable value object representing the unique identity of a UserAccount entity.
 */
public record UserId(UUID value) {
    public UserId {
        Objects.requireNonNull(value, "UserId value must not be null.");
    }

    public static UserId newId() {
        return new UserId(UUID.randomUUID());
    }

    public static UserId fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("UserId string must not be blank.");
        }
        return new UserId(UUID.fromString(raw.trim()));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
