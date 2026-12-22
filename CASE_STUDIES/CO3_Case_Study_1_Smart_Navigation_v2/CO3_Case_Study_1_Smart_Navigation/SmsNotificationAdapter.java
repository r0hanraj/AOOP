/**
 * Infrastructure Adapter: Sends SMS alerts via an external telecom gateway.
 */
public class SmsNotificationAdapter implements NotificationPort {
    @Override
    public void send(String recipient, String message) {
        System.out.println("  [INFRA: SMS Gateway] To " + recipient + " | " + message);
    }
}
