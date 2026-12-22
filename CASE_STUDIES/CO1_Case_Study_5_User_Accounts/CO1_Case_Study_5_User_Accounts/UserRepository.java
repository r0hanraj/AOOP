import java.util.Optional;

/**
 * Repository interface abstracting persistence and unique-email enforcement.
 */
public interface UserRepository {
    boolean existsByEmail(EmailAddress email);
    void save(UserAccount user);
    void updateEmailIndex(UserAccount user, EmailAddress oldEmail, EmailAddress newEmail);
    Optional<UserAccount> findById(UserId id);
    Optional<UserAccount> findByEmail(EmailAddress email);
}
