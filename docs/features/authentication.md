# Authentication (feature)

Platform detail: [authentication.md](../authentication.md).

## What the candidate does

1. Opens CareerFolio and chooses **Continue with Google** or **Continue with Microsoft**.
2. Completes the provider screen. Work and school Microsoft accounts are refused.
3. Lands in the app with a session. The first success creates the account.
4. Completes onboarding: persona, then profile.
5. Later visits reuse the session until it expires or they sign out.

There is no CareerFolio password, no emailed magic link, and no guest profile.

## Account surfaces

| Surface | Behaviour |
| --- | --- |
| Profile (account) | Display name from the provider, editable locally. Email is the verified provider email. |
| Sessions | Sign out this browser. Later: list active sessions. |
| Export | Download profile JSON, uploaded documents, and generated PDF/DOCX. |
| Delete | Confirm, then delete account-owned rows and objects. |
| Consent | AI processing and, in Phase 3, extension access. |

## Acceptance

- A verified Google or personal Microsoft account can sign in.
- An unverified email cannot create an account.
- The same verified email on Google and Microsoft resolves to one CareerFolio account.
- Sign-out clears cookies. Profile data remains.
- Export and deletion complete without leaving generated files behind.
