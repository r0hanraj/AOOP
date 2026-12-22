# Case Study 5 (CO-1): User Accounts, Email Verification & Contact Details
### Domain Modeling – Self-Enforcing Objects, Entities vs. Value Objects & Making Illegal States Unrepresentable

## 1. Overview
The legacy SaaS user management system stored emails, phone numbers, postal addresses, verification flags, and account status as raw primitives, Booleans, and nullable fields. That allowed malformed emails, "verified" users with no `verifiedAt` date, expired verification tokens being accepted, inconsistent phone formats, partial addresses, suspended users logging in, and duplicate accounts with different email capitalization.

This project redesigns the domain using **self-enforcing Value Objects**, a **sealed `EmailVerificationState` hierarchy**, an explicit **`AccountStatus` lifecycle**, and a **cross-aggregate `UserRegistrationService`** backed by a unique-email index.

## 2. How to Run
Requires Java 17 or newer. Open a terminal inside this folder:

    javac *.java
    java Main

## 3. Files in This Folder
| Group | Files |
|---|---|
| Value Objects | `UserId.java`, `EmailAddress.java`, `PhoneNumber.java`, `PostalAddress.java`, `VerificationToken.java` |
| Sealed Verification State | `EmailVerificationState.java`, `UnverifiedEmail.java`, `VerifiedEmail.java` |
| Entity & Lifecycle | `AccountStatus.java`, `UserAccount.java` |
| Cross-Aggregate Uniqueness | `UserRepository.java`, `InMemoryUserRepository.java`, `DuplicateEmailException.java`, `UserRegistrationService.java` |
| Demo Runner | `Main.java` |
| Documentation & Solution | `readme.md`, `Case_Study_5_CO1_Solution.pdf` |

## 4. Illegal States Eliminated by Construction
- **Invalid Email / Case Duplicates:** `EmailAddress.of()` validates syntax and normalizes to lowercase.
- **Verified without Timestamp:** `VerifiedEmail` requires a non-null `Instant verifiedAt`; `UnverifiedEmail` has no `verifiedAt` field at all.
- **Expired Token Acceptance:** `UserAccount.verifyEmail()` checks `token.isExpired(now)` before transitioning.
- **Inconsistent Phones:** `PhoneNumber.of()` normalizes all inputs to strict E.164 (`+919876543210`).
- **Partial Postal Addresses:** `PostalAddress` enforces all 4 fields non-blank; optionality is modeled via `Optional<PostalAddress>`.
- **Suspended/Deleted Login:** `AccountStatus.canLogin()` allows only `ACTIVE` accounts with `VerifiedEmail`.
