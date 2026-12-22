import java.time.Duration;
import java.time.Instant;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== CO-1 Case Study 5: User Accounts, Email Verification & Contact Details ===
");

        UserRepository repo = new InMemoryUserRepository();
        UserRegistrationService registrationService = new UserRegistrationService(repo);
        Instant t0 = Instant.parse("2026-12-22T10:00:00Z");

        // 1. Register user (case-insensitive normalization)
        UserAccount alice = registrationService.registerUser("  Alice.Smith@SaaSApp.com  ", t0);
        System.out.println("[OK] Registered: " + alice.email() + " | Status: " + alice.status());

        // 2. Duplicate email with different capitalization is BLOCKED
        try {
            registrationService.registerUser("alice.smith@saasapp.com", t0.plusSeconds(5));
        } catch (DuplicateEmailException ex) {
            System.out.println("[BLOCKED] Case-variant duplicate -> " + ex.getMessage());
        }

        // 3. Invalid email, invalid phone, and incomplete postal address are BLOCKED
        try {
            EmailAddress.of("not-an-email");
        } catch (IllegalArgumentException ex) {
            System.out.println("[BLOCKED] Invalid email -> " + ex.getMessage());
        }
        try {
            PhoneNumber.of("98765");
        } catch (IllegalArgumentException ex) {
            System.out.println("[BLOCKED] Invalid phone -> " + ex.getMessage());
        }
        try {
            new PostalAddress("12 MG Road", "Hyderabad", "", "India");
        } catch (IllegalArgumentException ex) {
            System.out.println("[BLOCKED] Incomplete postal address -> " + ex.getMessage());
        }

        // 4. Optional valid phone & complete postal address
        alice.updatePhoneNumber(PhoneNumber.of("+91 98765-43210"));
        alice.updatePostalAddress(new PostalAddress("12 MG Road", "Hyderabad", "500090", "India"));
        System.out.println("[OK] Contact updated -> Phone: " + alice.phoneNumber().orElseThrow()
                + " | Address: " + alice.postalAddress().orElseThrow());

        // 5. Expired verification token is BLOCKED (after 25 hours)
        String initialToken = ((UnverifiedEmail) alice.emailState()).token().value();
        try {
            alice.verifyEmail(initialToken, t0.plus(Duration.ofHours(25)));
        } catch (IllegalStateException ex) {
            System.out.println("[BLOCKED] Expired token -> " + ex.getMessage());
        }

        // 6. Reissue token & verify within TTL -> Account becomes ACTIVE and can log in
        Instant t1 = t0.plus(Duration.ofHours(26));
        VerificationToken freshToken = alice.reissueVerificationToken(t1, Duration.ofHours(12));
        alice.verifyEmail(freshToken.value(), t1.plus(Duration.ofMinutes(10)));
        System.out.println("[OK] Verified at: " + ((VerifiedEmail) alice.emailState()).verifiedAt()
                + " | Status: " + alice.status());
        System.out.println("[OK] " + alice.login());

        // 7. Changing verified email resets verification to UnverifiedEmail & PENDING_VERIFICATION
        Instant t2 = t1.plus(Duration.ofHours(2));
        VerificationToken newEmailToken = registrationService.changeUserEmail(alice.id(), "alice.new@saasapp.com", t2);
        System.out.println("[OK] Email changed to " + alice.email()
                + " | Verified? " + alice.emailState().isVerified() + " | Status: " + alice.status());
        alice.verifyEmail(newEmailToken.value(), t2.plusSeconds(30));

        // 8. Suspended and Deleted accounts cannot log in
        alice.suspend();
        try {
            alice.login();
        } catch (IllegalStateException ex) {
            System.out.println("[BLOCKED] Suspended login -> " + ex.getMessage());
        }
        alice.delete();
        try {
            alice.login();
        } catch (IllegalStateException ex) {
            System.out.println("[BLOCKED] Deleted login -> " + ex.getMessage());
        }
    }
}
