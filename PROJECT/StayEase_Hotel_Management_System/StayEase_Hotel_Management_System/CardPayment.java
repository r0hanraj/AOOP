public class CardPayment implements PaymentMethod {
    @Override
    public String getMethodName() {
        return "CARD";
    }

    @Override
    public String processPayment(String invoiceId, double amount) {
        if (amount <= 0) {
            throw new StayEaseException("Payment amount must be positive.");
        }
        return String.format("CARD payment of INR %.2f authorized for %s", amount, invoiceId);
    }
}
