public class CashPayment implements PaymentMethod {
    @Override
    public String getMethodName() {
        return "CASH";
    }

    @Override
    public String processPayment(String invoiceId, double amount) {
        if (amount <= 0) {
            throw new StayEaseException("Payment amount must be positive.");
        }
        return String.format("CASH payment of INR %.2f collected at front desk for %s", amount, invoiceId);
    }
}
