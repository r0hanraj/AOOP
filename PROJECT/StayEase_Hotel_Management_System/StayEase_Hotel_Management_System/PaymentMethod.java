/**
 * Common payment interface demonstrating Abstraction & Polymorphism.
 */
public interface PaymentMethod {
    String getMethodName();
    String processPayment(String invoiceId, double amount);
}
