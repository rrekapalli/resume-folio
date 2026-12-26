# Privacy

CareerFolio holds personal data, employment history, education records, and application material. The candidate owns that data. The product minimizes what a model, an extension, and a log can see.

This note is not legal advice. Before a public launch, run a jurisdiction-specific privacy review, including India’s Digital Personal Data Protection framework and the rules in force at launch.

## What is stored

| Store | Contents |
| --- | --- |
| Postgres `careerfolio` | Account, profile, evidence metadata, jobs, matches, resume JSON, applications, audit, usage |
| Object store | Uploaded resumes, certificates, generated PDF/DOCX |
| Cookies | Session JWTs |
| Preferences JSON | Appearance and chrome |

## What a model may see

Only the slice required for the current operation, and only after AI-processing consent. Private and excluded records stay out. Full uploads are not sent when extracted text or selected records suffice. See [java-backend-ai.md](./java-backend-ai.md).

Settings names the provider class so the candidate can see whether a cloud API or a configured local endpoint is in the path.

## What the extension may see (Phase 3)

Field metadata for the current page, after an explicit action. Profile fields needed for the approved fill. Not unrelated page content, not third-party passwords, not session cookies of the job site.

## Data minimization

- Request only the fields needed for the current operation.
- Do not transmit the entire master profile to a model when a subset is sufficient.
- Do not collect unrelated website content.
- Avoid retaining full job-site page HTML.
- Keep third-party login credentials out of the product.
- Define retention for uploads, prompts, outputs, and logs before public launch.
- Provide export and deletion.

## Logging

Logs may include account id, resource ids, job ids, provider name, token counts, and error codes. They omit resume bodies, application answers, form values, document text, and secrets.

## Candidate rights

- View and correct profile data
- Export profile and generated documents
- Delete uploaded documents
- Disconnect browser extensions
- Revoke sessions and tokens
- Request account deletion
- Control optional AI processing
- Understand which external model providers process data

## Children

Initial service is adult-only unless a compliant model is deliberately designed.

## What CareerFolio does not do

- Sell profile data or train a public model on candidate resumes
- Store job-portal passwords
- Mark an application submitted because a form was filled
- Claim a document was independently authenticated when it was not
