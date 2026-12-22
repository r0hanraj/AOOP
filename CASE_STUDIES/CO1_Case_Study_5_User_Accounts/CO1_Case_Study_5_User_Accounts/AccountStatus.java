/**
 * Explicit lifecycle states for a SaaS UserAccount.
 * Only ACTIVE accounts are permitted to log in.
 */
public enum AccountStatus {
    PENDING_VERIFICATION,
    ACTIVE,
    SUSPENDED,
    DELETED;

    public boolean canLogin() {
        return this == ACTIVE;
    }
}
