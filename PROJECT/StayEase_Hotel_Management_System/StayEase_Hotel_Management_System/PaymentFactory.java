/**
 * Factory Design Pattern for selecting a PaymentMethod implementation at runtime.
 */
public final class PaymentFactory {
    private PaymentFactory() {}

    public static PaymentMethod createPayment(String mode) {
        if (mode == null || mode.isBlank()) {
            throw new StayEaseException("Payment mode must not be blank.");
        }
        return switch (mode.trim().toUpperCase()) {
            case "CASH" -> new CashPayment();
            case "CARD" -> new CardPayment();
            case "UPI" -> new UpiPayment();
            default -> throw new StayEaseException("Unsupported payment mode: " + mode + " (use CASH, CARD, or UPI)");
        };
    }
}
