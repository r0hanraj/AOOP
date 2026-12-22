import java.util.Objects;

/**
 * Reservation entity enforcing valid stay lifecycle transitions:
 *   CONFIRMED -> CHECKED_IN -> CHECKED_OUT
 *   CONFIRMED -> CANCELLED
 * Cancellation after check-in or check-out is strictly prohibited.
 */
public class Reservation {
    private final String reservationId;
    private final String guestId;
    private final String roomNumber;
    private final DateRange stayPeriod;
    private ReservationStatus status;

    public Reservation(String reservationId, String guestId, String roomNumber, DateRange stayPeriod, ReservationStatus status) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new StayEaseException("Reservation ID must not be blank.");
        }
        if (guestId == null || guestId.isBlank()) {
            throw new StayEaseException("Guest ID must not be blank.");
        }
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new StayEaseException("Room number must not be blank.");
        }
        this.reservationId = reservationId.trim().toUpperCase();
        this.guestId = guestId.trim().toUpperCase();
        this.roomNumber = roomNumber.trim().toUpperCase();
        this.stayPeriod = Objects.requireNonNull(stayPeriod, "Stay period required.");
        this.status = Objects.requireNonNull(status, "Status required.");
    }

    public String getReservationId() { return reservationId; }
    public String getGuestId() { return guestId; }
    public String getRoomNumber() { return roomNumber; }
    public DateRange getStayPeriod() { return stayPeriod; }
    public ReservationStatus getStatus() { return status; }

    /**
     * Returns true if this reservation currently holds the room (blocks overlapping bookings).
     */
    public boolean occupiesRoom() {
        return status == ReservationStatus.CONFIRMED || status == ReservationStatus.CHECKED_IN;
    }

    public void checkIn() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidBookingStateException(
                    "Cannot check in reservation " + reservationId + " from status: " + status);
        }
        this.status = ReservationStatus.CHECKED_IN;
    }

    public void checkOut() {
        if (status != ReservationStatus.CHECKED_IN) {
            throw new InvalidBookingStateException(
                    "Cannot check out reservation " + reservationId + " from status: " + status);
        }
        this.status = ReservationStatus.CHECKED_OUT;
    }

    public void cancel() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new InvalidBookingStateException(
                    "Cannot cancel reservation " + reservationId + " once status is: " + status);
        }
        this.status = ReservationStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return String.format("%-8s | Guest: %-6s | Room: %-4s | %-28s | Status: %s",
                reservationId, guestId, roomNumber, stayPeriod, status);
    }
}
