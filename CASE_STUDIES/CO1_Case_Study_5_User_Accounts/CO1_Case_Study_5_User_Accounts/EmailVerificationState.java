/**
 * Sealed hierarchy that makes illegal email-verification states unrepresentable at compile time:
 * - UnverifiedEmail ALWAYS has a VerificationToken and NEVER has a verifiedAt timestamp.
 * - VerifiedEmail ALWAYS has a non-null verifiedAt timestamp and NEVER holds a pending token.
 */
public sealed interface EmailVerificationState permits UnverifiedEmail, VerifiedEmail {
    EmailAddress email();
    boolean isVerified();
}
