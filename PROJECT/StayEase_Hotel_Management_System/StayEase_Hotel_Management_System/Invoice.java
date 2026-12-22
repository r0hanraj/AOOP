import java.time.LocalDate;

/**
 * Immutable billing invoice generated at check-out.
 */
public class Invoice {
    private final String invoiceId;
    private final String reservationId;
    private final String guestId;
    private final String roomNumber;
    private final int nights;
    private final double roomTariffTotal;
    private final double extraServiceCharges;
    private final double grandTotal;
    private final String paymentMethod;
    private final LocalDate issuedDate;

    public Invoice(
            String invoiceId,
            String reservationId,
            String guestId,
            String roomNumber,
            int nights,
            double roomTariffTotal,
            double extraServiceCharges,
            String paymentMethod,
            LocalDate issuedDate
    ) {
        if (extraServiceCharges < 0) {
            throw new StayEaseException("Extra service charges cannot be negative.");
        }
        this.invoiceId = invoiceId;
        this.reservationId = reservationId;
        this.guestId = guestId;
        this.roomNumber = roomNumber;
        this.nights = nights;
        this.roomTariffTotal = roomTariffTotal;
        this.extraServiceCharges = extraServiceCharges;
        this.grandTotal = Math.round((roomTariffTotal + extraServiceCharges) * 100.0) / 100.0;
        this.paymentMethod = paymentMethod;
        this.issuedDate = issuedDate;
    }

    public String getInvoiceId() { return invoiceId; }
    public String getReservationId() { return reservationId; }
    public String getGuestId() { return guestId; }
    public String getRoomNumber() { return roomNumber; }
    public int getNights() { return nights; }
    public double getRoomTariffTotal() { return roomTariffTotal; }
    public double getExtraServiceCharges() { return extraServiceCharges; }
    public double getGrandTotal() { return grandTotal; }
    public String getPaymentMethod() { return paymentMethod; }
    public LocalDate getIssuedDate() { return issuedDate; }

    public String formatReceipt(String guestName, RoomType roomType) {
        StringBuilder sb = new StringBuilder();
        sb.append("+--------------------------------------------------+
");
        sb.append("|               STAYEASE HOTEL INVOICE             |
");
        sb.append("+--------------------------------------------------+
");
        sb.append(String.format("| Invoice ID     : %-31s |
", invoiceId));
        sb.append(String.format("| Date           : %-31s |
", issuedDate));
        sb.append(String.format("| Reservation ID : %-31s |
", reservationId));
        sb.append(String.format("| Guest          : %-31s |
", guestName + " (" + guestId + ")"));
        sb.append(String.format("| Room           : %-31s |
", roomNumber + " (" + roomType + ")"));
        sb.append(String.format("| Nights         : %-31d |
", nights));
        sb.append(String.format("| Room Tariff    : INR %-27.2f |
", roomTariffTotal));
        sb.append(String.format("| Guest Services : INR %-27.2f |
", extraServiceCharges));
        sb.append(String.format("| GRAND TOTAL    : INR %-27.2f |
", grandTotal));
        sb.append(String.format("| Payment Mode   : %-31s |
", paymentMethod));
        sb.append("+--------------------------------------------------+
");
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%-8s | Res: %-8s | Guest: %-6s | Room: %-4s | Total: INR %9.2f | %s | %s",
                invoiceId, reservationId, guestId, roomNumber, grandTotal, paymentMethod, issuedDate);
    }
}
