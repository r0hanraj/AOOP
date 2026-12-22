import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Entity & Aggregate Root representing a SaaS User Account.
 * All fields are private and mutated exclusively through invariant-enforcing domain methods.
 */
public final class UserAccount {
    private final UserId id;
    private EmailVerificationState emailState;
    private Optional<PhoneNumber> phoneNumber;
    private Optional<PostalAddress> postalAddress;
    private AccountStatus status;
    private final Instant createdAt;

    private UserAccount(
            UserId id,
            EmailVerificationState emailState,
            Optional<PhoneNumber> phoneNumber,
            Optional<PostalAddress> postalAddress,
            AccountStatus status,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "id required");
        this.emailState = Objects.requireNonNull(emailState, "emailState required");
        this.phoneNumber = Objects.requireNonNull(phoneNumber, "phoneNumber optional required");
        this.postalAddress = Objects.requireNonNull(postalAddress, "postalAddress optional required");
        this.status = Objects.requireNonNull(status, "status required");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt required");
    }

    /**
     * Registers a new user in PENDING_VERIFICATION state with a fresh verification token.
     */
    public static UserAccount register(EmailAddress email, Instant now) {
        Objects.requireNonNull(email, "Email required");
        Objects.requireNonNull(now, "Timestamp required");
        VerificationToken token = VerificationToken.issueAt(now, VerificationToken.DEFAULT_TTL);
        return new UserAccount(
                UserId.newId(),
                new UnverifiedEmail(email, token),
                Optional.empty(),
                Optional.empty(),
                AccountStatus.PENDING_VERIFICATION,
                now
        );
    }

    public UserId id() { return id; }
    public EmailAddress email() { return emailState.email(); }
    public EmailVerificationState emailState() { return emailState; }
    public Optional<PhoneNumber> phoneNumber() { return phoneNumber; }
    public Optional<PostalAddress> postalAddress() { return postalAddress; }
    public AccountStatus status() { return status; }
    public Instant createdAt() { return createdAt; }

    /**
     * Verifies the pending email using the supplied token and transitions PENDING_VERIFICATION -> ACTIVE.
     */
    public void verifyEmail(String rawToken, Instant now) {
        Objects.requireNonNull(now, "Timestamp required");
        ensureNotDeleted("verify email");

        if (emailState instanceof VerifiedEmail) {
            throw new IllegalStateException("Email is already verified.");
        }
        UnverifiedEmail unverified = (UnverifiedEmail) emailState;
        if (!unverified.token().matches(rawToken)) {
            throw new IllegalArgumentException("Invalid verification token.");
        }
        if (unverified.token().isExpired(now)) {
            throw new IllegalStateException("Verification token has expired. Request a new token.");
        }
        this.emailState = new VerifiedEmail(unverified.email(), now);
        if (this.status == AccountStatus.PENDING_VERIFICATION) {
            this.status = AccountStatus.ACTIVE;
        }
    }

    /**
     * Reissues a fresh verification token (e.g., after the previous token expired).
     */
    public VerificationToken reissueVerificationToken(Instant now, Duration ttl) {
        Objects.requireNonNull(now, "Timestamp required");
        ensureNotDeleted("reissue token");
        if (emailState instanceof VerifiedEmail) {
            throw new IllegalStateException("Cannot reissue token for an already verified email.");
        }
        VerificationToken fresh = VerificationToken.issueAt(now, ttl);
        this.emailState = new UnverifiedEmail(emailState.email(), fresh);
        return fresh;
    }

    /**
     * Changing a user's email invalidates prior verification, issues a new token,
     * and sets status back to PENDING_VERIFICATION (unless account is SUSPENDED).
     */
    public VerificationToken changeEmail(EmailAddress newEmail, Instant now) {
        Objects.requireNonNull(newEmail, "New email required");
        Objects.requireNonNull(now, "Timestamp required");
        ensureNotDeleted("change email");

        if (emailState.email().equals(newEmail)) {
            throw new IllegalArgumentException("New email must differ from current email.");
        }
        VerificationToken fresh = VerificationToken.issueAt(now, VerificationToken.DEFAULT_TTL);
        this.emailState = new UnverifiedEmail(newEmail, fresh);
        if (this.status == AccountStatus.ACTIVE) {
            this.status = AccountStatus.PENDING_VERIFICATION;
        }
        return fresh;
    }

    public void updatePhoneNumber(PhoneNumber phone) {
        ensureNotDeleted("update phone number");
        this.phoneNumber = Optional.ofNullable(phone);
    }

    public void updatePostalAddress(PostalAddress address) {
        ensureNotDeleted("update postal address");
        this.postalAddress = Optional.ofNullable(address);
    }

    public void suspend() {
        ensureNotDeleted("suspend account");
        if (this.status == AccountStatus.SUSPENDED) {
            throw new IllegalStateException("Account is already suspended.");
        }
        this.status = AccountStatus.SUSPENDED;
    }

    public void reactivate() {
        ensureNotDeleted("reactivate account");
        if (this.status != AccountStatus.SUSPENDED) {
            throw new IllegalStateException("Only suspended accounts can be reactivated.");
        }
        this.status = emailState.isVerified()
                ? AccountStatus.ACTIVE
                : AccountStatus.PENDING_VERIFICATION;
    }

    public void delete() {
        if (this.status == AccountStatus.DELETED) {
            throw new IllegalStateException("Account is already deleted.");
        }
        this.status = AccountStatus.DELETED;
    }

    /**
     * Enforces login eligibility: account must be ACTIVE and email must be VerifiedEmail.
     */
    public String login() {
        if (!status.canLogin()) {
            throw new IllegalStateException("Login denied: account status is " + status);
        }
        if (!emailState.isVerified()) {
            throw new IllegalStateException("Login denied: email is not verified.");
        }
        return "Login succeeded for " + email() + " (UserId=" + id + ")";
    }

    private void ensureNotDeleted(String action) {
        if (this.status == AccountStatus.DELETED) {
            throw new IllegalStateException("Cannot " + action + ": account is DELETED.");
        }
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof UserAccount other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
