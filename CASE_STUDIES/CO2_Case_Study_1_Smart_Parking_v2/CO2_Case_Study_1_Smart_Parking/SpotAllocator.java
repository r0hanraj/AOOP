import java.util.Optional;

/**
 * Design-by-Contract specification for the University Smart Parking Management System.
 *
 * <h2>Class Invariants (must hold before and after every public method call)</h2>
 * <ul>
 *   <li><b>INV-1 (Capacity Conservation):</b> {@code totalSpots() == availableSpots() + occupiedSpots()}
 *       and {@code 0 <= occupiedSpots() <= totalSpots()}.</li>
 *   <li><b>INV-2 (No Double Allocation):</b> No parking spot is assigned to more than one active vehicle
 *       at the same time, and no vehicle plate holds more than one active spot at the same time.</li>
 *   <li><b>INV-3 (Restriction Compliance):</b> Every currently occupied spot satisfies
 *       {@code spot.isCompatibleWith(assignedVehicle)}.</li>
 * </ul>
 *
 * <h2>Six Additional Contract Clauses (Not Expressible in the Method Signature)</h2>
 * <ol>
 *   <li><b>Null-Handling Policy:</b> Passing {@code null} to any method throws
 *       {@link IllegalArgumentException} (or {@link NullPointerException}) immediately without
 *       mutating internal state.</li>
 *   <li><b>Failure Atomicity:</b> If {@code allocate} or {@code release} fails (returns empty or
 *       throws an exception), the allocator state remains completely unchanged.</li>
 *   <li><b>Immutability &amp; No Aliasing:</b> Returned {@link AllocationTicket} objects are immutable
 *       snapshots; external code cannot mutate internal allocator state through returned values.</li>
 *   <li><b>Duplicate Allocation Rejection:</b> Calling {@code allocate} for a vehicle plate that
 *       already holds an active spot MUST throw {@link IllegalStateException} rather than allocating
 *       a second spot.</li>
 *   <li><b>Thread-Safety Guarantee:</b> All public operations are synchronized / thread-safe so
 *       concurrent callers cannot cause double allocation or violate capacity invariants.</li>
 *   <li><b>Idempotent Release Failure:</b> Calling {@code release} with an unknown or already-released
 *       spot ID returns {@code false} cleanly without throwing an exception or altering counts.</li>
 * </ol>
 */
public interface SpotAllocator {

    /**
     * Allocates an available, restriction-compatible parking spot to the specified vehicle.
     *
     * <p><b>Preconditions (Caller Responsibility):</b>
     * <ul>
     *   <li>{@code vehicle != null}</li>
     *   <li>{@code vehicle} does not already occupy an active spot in this allocator.</li>
     * </ul>
     *
     * <p><b>Postconditions (Implementer Responsibility):</b>
     * <ul>
     *   <li>Never returns {@code null} (returns {@link Optional#empty()} if no compatible spot is free).</li>
     *   <li>If present, the returned ticket references a spot that was previously free and is compatible
     *       with {@code vehicle}.</li>
     *   <li>If present, {@code occupiedSpots()} increases by exactly 1 and {@code availableSpots()}
     *       decreases by exactly 1.</li>
     *   <li>If empty, {@code occupiedSpots()} and {@code availableSpots()} are unchanged.</li>
     * </ul>
     *
     * @param vehicle the vehicle requesting a parking spot (non-null)
     * @return an {@link Optional} containing the immutable {@link AllocationTicket}, or empty if full
     * @throws IllegalArgumentException if {@code vehicle} is {@code null}
     * @throws IllegalStateException    if {@code vehicle} is already parked in the lot
     */
    Optional<AllocationTicket> allocate(Vehicle vehicle);

    /**
     * Releases a previously allocated parking spot.
     *
     * <p><b>Preconditions (Caller Responsibility):</b>
     * <ul>
     *   <li>{@code spotId != null && !spotId.isBlank()}</li>
     * </ul>
     *
     * <p><b>Postconditions (Implementer Responsibility):</b>
     * <ul>
     *   <li>If the spot was occupied, it becomes free, {@code occupiedSpots()} decreases by 1,
     *       {@code availableSpots()} increases by 1, and returns {@code true}.</li>
     *   <li>If the spot does not exist or was already free, state is unchanged and returns {@code false}.</li>
     * </ul>
     *
     * @param spotId the identifier of the spot to release
     * @return {@code true} if an occupied spot was released; {@code false} otherwise
     * @throws IllegalArgumentException if {@code spotId} is {@code null} or blank
     */
    boolean release(String spotId);

    /**
     * Checks whether a given vehicle plate currently holds an active spot.
     *
     * @param plateNumber non-null, non-blank vehicle plate
     * @return {@code true} if currently parked
     */
    boolean isVehicleParked(String plateNumber);

    /** @return total number of managed parking spots (>= 0) */
    int totalSpots();

    /** @return number of currently free parking spots */
    int availableSpots();

    /** @return number of currently occupied parking spots */
    int occupiedSpots();
}
