# Case Study 5 (CO-1): User Accounts, Email Verification & Contact Details
**Course:** Advanced Object-Oriented Programming with Java | **A.Y.:** 2026–27  
**Student:** B. Rohan (2520030319)  
**Module Focus:** Domain Modeling – Self-Enforcing Objects, Entities vs. Value Objects & Making Illegal States Unrepresentable

---

## 1. Overview
The legacy SaaS user account system stored emails, phone numbers, postal addresses, verification flags, and account status as raw primitives, Booleans, and nullable fields. That allowed malformed emails, "verified" users without a verification timestamp, accepted expired tokens, inconsistent phone formats, incomplete postal addresses, suspended users logging in, and duplicate accounts differing only in capitalization.

This project redesigns the domain in pure **Java 17+** using self-enforcing Value Objects, a `sealed` verification-state hierarchy, an explicit `AccountStatus` lifecycle, and a cross-aggregate `UserRegistrationService` backed by an atomic unique-email index.

---

## 2. How to Compile and Run
Requires **Java 17 or newer** (no external libraries). Open PowerShell or WSL inside this folder:

```bash
javac *.java
java Main
```

`Main.java` runs an end-to-end demonstration covering valid registration, blocked case-variant duplicate emails, invalid email/phone/address rejection, expired token rejection, token reissue and verification, email-change re-verification, and blocked logins for suspended and deleted accounts.

---

## 3. Tech Stack & Java Features Used
- **Java 17+ `record` classes:** Immutable Value Objects with value-based `equals`/`hashCode` (`UserId`, `PostalAddress`, `UnverifiedEmail`, `VerifiedEmail`).
- **`sealed interface ... permits ...`:** Closed union for email verification state (`EmailVerificationState`).
- **Standard APIs:** `java.util.regex.Pattern` (email/phone validation), `java.security.SecureRandom` + `Base64` (token generation), `java.time.Instant` & `Duration` (token expiry), `Optional` (optional contact info), `enum` (`AccountStatus`), and `ConcurrentHashMap` (atomic unique-email index).

---

## 4. CO-1 Topic Mapping (Problem → Concept → Java Implementation)
| Scenario Problem | CO-1 Topic Mapped | Java Files | How It Is Applied |
|---|---|---|---|
| Invalid email formats & case-variant duplicates | Domain invariants & self-enforcing Value Objects | `EmailAddress.java` | Validates format via regex on creation and normalizes to trimmed lowercase so `Alice@x.com` and `alice@x.com` are equal. |
| Inconsistent phone number formats | Self-enforcing Value Objects | `PhoneNumber.java` | Strips spaces/hyphens/parentheses and enforces canonical E.164 format (`+[country][digits]`). |
| Incomplete postal addresses | All-or-nothing Value Object & optionality | `PostalAddress.java`, `UserAccount.java` | `PostalAddress` requires `street`, `city`, `postalCode`, and `country` to all be non-blank; absence is modeled via `Optional<PostalAddress>`. |
| Expired verification tokens being accepted | Domain invariants & Value Objects | `VerificationToken.java`, `UserAccount.java` | Generates a `SecureRandom` token with a 24-hour default TTL (`expiresAt`); `verifyEmail()` rejects expired tokens. |
| User marked "verified" with no `verifiedAt` timestamp | Making illegal states unrepresentable | `EmailVerificationState.java`, `UnverifiedEmail.java`, `VerifiedEmail.java` | Sealed hierarchy ensures `UnverifiedEmail` carries a `VerificationToken` (no `verifiedAt`) and `VerifiedEmail` carries a non-null `verifiedAt` (no pending token). |
| Suspended/deleted users logging in & account lifecycle | Entity / Aggregate Root & state rules | `UserAccount.java`, `UserId.java`, `AccountStatus.java` | `UserAccount` holds persistent `UserId` identity; `login()` permits only `ACTIVE` accounts with `VerifiedEmail`; `changeEmail()` resets verification and moves active accounts back to `PENDING_VERIFICATION`; `DELETED` blocks further mutations. |
| Duplicate emails across all registered accounts | Cross-aggregate invariant (Domain Service + Repository) | `UserRegistrationService.java`, `UserRepository.java`, `InMemoryUserRepository.java`, `DuplicateEmailException.java` | Because one `UserAccount` cannot inspect other accounts, uniqueness is enforced outside the single entity using atomic `ConcurrentHashMap.putIfAbsent()` to simulate a database `UNIQUE` constraint on normalized email. |

---

## 5. Files in This Folder (15 Java Files + Docs)
| Group | Files |
|---|---|
| **Value Objects** | `UserId.java`, `EmailAddress.java`, `PhoneNumber.java`, `PostalAddress.java`, `VerificationToken.java` |
| **Sealed Verification State** | `EmailVerificationState.java`, `UnverifiedEmail.java`, `VerifiedEmail.java` |
| **Entity & Lifecycle** | `AccountStatus.java`, `UserAccount.java` |
| **Cross-Aggregate Uniqueness** | `UserRepository.java`, `InMemoryUserRepository.java`, `DuplicateEmailException.java`, `UserRegistrationService.java` |
| **Demo Runner & Docs** | `Main.java`, `readme.md`, `Case_Study_5_CO1_Solution.pdf` |
