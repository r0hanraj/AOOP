import java.time.Instant;
import java.util.Objects;

/**
 * Immutable ticket returned upon a successful spot allocation.
 * Immutability guarantees that callers cannot alias or corrupt allocator state.
 */
public record AllocationTicket(
        String ticketId,
        String spotId,
        String vehiclePlate,
        ZoneRestriction spotRestriction,
        Instant allocatedAt
) {
    public AllocationTicket {
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("ticketId must not be blank.");
        }
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("spotId must not be blank.");
        }
        if (vehiclePlate == null || vehiclePlate.isBlank()) {
            throw new IllegalArgumentException("vehiclePlate must not be blank.");
        }
        Objects.requireNonNull(spotRestriction, "spotRestriction must not be null.");
        Objects.requireNonNull(allocatedAt, "allocatedAt must not be null.");
    }
}
