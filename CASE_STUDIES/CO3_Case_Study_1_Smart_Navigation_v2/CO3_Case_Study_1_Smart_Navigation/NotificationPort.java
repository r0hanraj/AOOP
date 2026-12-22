/**
 * Domain Port (Driven): Abstracts delivery notifications (SMS, Push, Email).
 */
public interface NotificationPort {
    void send(String recipient, String message);
}
