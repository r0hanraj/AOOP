import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory repository simulating a database UNIQUE constraint on normalized email.
 * Uses atomic putIfAbsent() so concurrent registrations with the same email cannot both succeed.
 */
public class InMemoryUserRepository implements UserRepository {
    private final ConcurrentHashMap<UserId, UserAccount> usersById = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<EmailAddress, UserId> emailUniqueIndex = new ConcurrentHashMap<>();

    @Override
    public boolean existsByEmail(EmailAddress email) {
        return emailUniqueIndex.containsKey(email);
    }

    @Override
    public void save(UserAccount user) {
        UserId existingOwner = emailUniqueIndex.putIfAbsent(user.email(), user.id());
        if (existingOwner != null && !existingOwner.equals(user.id())) {
            throw new DuplicateEmailException(user.email());
        }
        usersById.put(user.id(), user);
    }

    @Override
    public void updateEmailIndex(UserAccount user, EmailAddress oldEmail, EmailAddress newEmail) {
        UserId existingOwner = emailUniqueIndex.putIfAbsent(newEmail, user.id());
        if (existingOwner != null && !existingOwner.equals(user.id())) {
            throw new DuplicateEmailException(newEmail);
        }
        emailUniqueIndex.remove(oldEmail, user.id());
        usersById.put(user.id(), user);
    }

    @Override
    public Optional<UserAccount> findById(UserId id) {
        return Optional.ofNullable(usersById.get(id));
    }

    @Override
    public Optional<UserAccount> findByEmail(EmailAddress email) {
        UserId id = emailUniqueIndex.get(email);
        return id == null ? Optional.empty() : Optional.ofNullable(usersById.get(id));
    }
}
