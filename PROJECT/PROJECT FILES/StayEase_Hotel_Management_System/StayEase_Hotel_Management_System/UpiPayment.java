public class UpiPayment implements PaymentMethod {
    @Override
    public String getMethodName() {
        return "UPI";
    }

    @Override
    public String processPayment(String invoiceId, double amount) {
        if (amount <= 0) {
            throw new StayEaseException("Payment amount must be positive.");
        }
        return String.format("UPI instant payment of INR %.2f verified for %s", amount, invoiceId);
    }
}
