import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Immutable Value Object representing a guest's stay period [checkIn, checkOut).
 * Guarantees checkIn is strictly before checkOut (at least 1 night).
 * Half-open interval logic allows back-to-back stays where Guest A checks out
 * on the same morning Guest B checks in.
 */
public final class DateRange {
    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new InvalidDateRangeException("Check-in and check-out dates must not be null.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException(
                    "Check-out date (" + checkOut + ") must be after check-in date (" + checkIn + ").");
        }
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /**
     * Returns true if this stay overlaps with another stay.
     * Consecutive stays (e.g., Jan 1-3 and Jan 3-5) do NOT overlap.
     */
    public boolean overlapsWith(DateRange other) {
        Objects.requireNonNull(other, "Other DateRange must not be null.");
        return this.checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(this.checkOut);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DateRange that)) return false;
        return checkIn.equals(that.checkIn) && checkOut.equals(that.checkOut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkIn, checkOut);
    }

    @Override
    public String toString() {
        return checkIn + " to " + checkOut + " (" + getNights() + " night" + (getNights() > 1 ? "s" : "") + ")";
    }
}
