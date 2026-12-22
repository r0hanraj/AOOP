import java.time.Instant;
import java.util.Objects;

/**
 * Domain Service responsible for cross-aggregate rules (global email uniqueness).
 * An individual UserAccount cannot know what emails other accounts hold, so uniqueness
 * is checked here AND backed by the repository/database UNIQUE constraint.
 */
public final class UserRegistrationService {
    private final UserRepository repository;

    public UserRegistrationService(UserRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository required");
    }

    public UserAccount registerUser(String rawEmail, Instant now) {
        EmailAddress email = EmailAddress.of(rawEmail);
        if (repository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        UserAccount user = UserAccount.register(email, now);
        // Atomic save catches race conditions if two requests pass existsByEmail simultaneously
        repository.save(user);
        return user;
    }

    public VerificationToken changeUserEmail(UserId userId, String rawNewEmail, Instant now) {
        UserAccount user = repository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        EmailAddress oldEmail = user.email();
        EmailAddress newEmail = EmailAddress.of(rawNewEmail);

        if (repository.existsByEmail(newEmail)) {
            throw new DuplicateEmailException(newEmail);
        }
        VerificationToken token = user.changeEmail(newEmail, now);
        repository.updateEmailIndex(user, oldEmail, newEmail);
        return token;
    }
}
