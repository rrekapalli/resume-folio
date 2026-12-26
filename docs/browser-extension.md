# Browser extension

Phase 3. Chrome and Edge, Manifest V3, one Chromium codebase. Candidate-facing workflow: [features/browser-extension.md](./features/browser-extension.md).

The extension is a companion. The web app remains the profile, the studio, and the tracker.

## Components

| Component | Responsibility |
| --- | --- |
| Manifest | Metadata and least-privilege permissions |
| Content script | Detect forms and interact with page elements |
| Background service worker | Events and authenticated API calls |
| Side panel | Mappings, suggestions, candidate controls |
| Field mapper | Map fields to profile attributes |
| Site adapters | Known site-specific controls |
| Auth manager | Short-lived extension credentials |
| Audit module | User-approved autofill events, without unrelated page data |

## Pairing

1. Signed-in candidate opens Settings → Extensions → Connect.
2. The web app starts pairing and shows a one-time code or confirm screen.
3. The extension completes pairing and stores a short-lived token.
4. The API lists the installation. Revoke invalidates the token.

Long-lived refresh tokens never enter page scripts. Message origins and sender identity are validated.

## Field mapping

**Layer 1 — deterministic:** known names and ids, autocomplete attributes, standard labels, site adapters.

**Layer 2 — semantic:** label, surrounding text, placeholder, ARIA, input type, profile schema.

**Layer 3 — AI-assisted:** send a minimal field description, not the entire page. Return a structured proposal. Ambiguous or consequential fields require validation and approval.

Years of experience are derived from employment dates only when that derivation is defensible. Otherwise the candidate is asked.

## Field types

Initial: text, email, telephone, URL, textarea, standard select, radio, checkbox, date, file upload where browser APIs and the site allow.

Advanced controls (custom widgets, multi-select, rich text, iframes, multi-step) need adapters. When reliable interaction cannot be established, report the field as unsupported.

## Dynamic forms

- Observe newly added fields where appropriate.
- Re-scan after the candidate moves to another step.
- Avoid continuous indiscriminate monitoring.
- Do not fill hidden or disabled fields.
- Do not trigger submit.
- Dispatch input/change events for framework-controlled fields.
- Verify the visible field reflects the intended value.
- Report fields that could not be filled.

## File upload

The candidate selects which resume version to upload. The extension does not upload a document without an explicit action.

## Application questions

Detect question text and constraints. Send the question plus relevant evidence. Show the proposed answer. Fill only after edit and approval.

Do not automatically answer legally significant declarations, demographic questions, disability questions, criminal-history questions, work authorization, salary commitments, conflict-of-interest declarations, or consent statements. Those stay candidate-completed or require explicit field-level approval with clear context.

## Restrictions

- Do not bypass CAPTCHA, MFA, bot detection, paywalls, authentication, or access controls.
- Do not collect third-party credentials.
- Do not store third-party session cookies or passwords.
- Do not silently scrape unrelated content.
- Respect site terms and applicable law.
- Provide a manual fallback when a site blocks automation.

## Security

- Narrowest practical host permissions.
- Prefer optional host permissions requested when the candidate chooses a site.
- Do not request all websites by default.
- Secrets stay out of content scripts.
- Authenticated calls go through the background worker.
- Treat page content as untrusted.
- Defend against prompt injection in pages and job text.
- Do not execute code returned by an LLM.
- Connected-extension list and revoke live in Settings.

## Compatibility testing

Plain HTML, React, Angular, and Vue controlled forms; multi-step and dynamic forms; standard and custom dropdowns; radio and checkbox groups; file uploads; iframes where permitted. Maintain a matrix of supported sites. Do not claim universal compatibility.
