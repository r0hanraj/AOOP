import java.util.regex.Pattern;

/**
 * Encapsulated Guest entity with input validation on name, phone, and email.
 */
public class Guest {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\-\\s]{10,15}$");

    private final String guestId;
    private String fullName;
    private String phone;
    private String email;

    public Guest(String guestId, String fullName, String phone, String email) {
        if (guestId == null || guestId.isBlank()) {
            throw new StayEaseException("Guest ID must not be blank.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new StayEaseException("Guest name must not be blank.");
        }
        if (phone == null || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new StayEaseException("Invalid phone number: " + phone);
        }
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new StayEaseException("Invalid email address: " + email);
        }
        this.guestId = guestId.trim().toUpperCase();
        this.fullName = fullName.trim();
        this.phone = phone.trim();
        this.email = email.trim().toLowerCase();
    }

    public String getGuestId() { return guestId; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("%-6s | %-20s | %-15s | %s", guestId, fullName, phone, email);
    }
}
