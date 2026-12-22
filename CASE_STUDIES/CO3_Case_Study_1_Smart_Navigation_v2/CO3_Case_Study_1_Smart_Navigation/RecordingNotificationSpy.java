import java.util.*;

/**
 * Pure in-memory NotificationPort spy that records emitted alerts for assertions.
 */
public class RecordingNotificationSpy implements NotificationPort {
    private final List<String> sentMessages = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        sentMessages.add(recipient + ": " + message);
    }

    public List<String> messages() {
        return Collections.unmodifiableList(sentMessages);
    }
}
