# Object model

The master profile is the underlying data structure. Jobs, matches, resume commits, and applications are views and pursuits around that profile.

Nothing that can be a typed record is stored only as a paragraph in a resume file.

## Identity

Each object has a stable id that never changes when the title or wording changes.

| Form | Example | Role |
| --- | --- | --- |
| Opaque id | UUID | Persistence, URLs, foreign keys |
| Display label | Employer name, job title, skill name | Human |
| Account | `account_id` | Tenant scope. Every candidate-owned row carries it. |
| Provenance | `CANDIDATE_ENTERED` … | How the record was born or last confirmed |
| Commit | resume commit id | Immutable presentation snapshot |

External ids are non-guessable. Authorization is checked on every read and write.

## Account and profile

| Object | Holds |
| --- | --- |
| Account | Google or Microsoft identity, verified email, display name, persona, consent, preferences |
| Candidate profile | One per account in v1. Contact, links, completeness cache |
| Professional summary | Headline and summary text; several variants allowed |
| Contact / link | Email, phone, location, LinkedIn, GitHub, portfolio |

## Career records

| Object | Holds |
| --- | --- |
| Education | Institution, qualification, field, dates, details |
| Employment | Employer, title, dates, location, type, arrangement, department, current flag, private reason for leaving |
| Employment responsibility | Ordinary duties. Not an achievement. |
| Employment achievement | Outcome, optional metric, confirmation state |
| Skill | Canonical name, category, synonyms |
| Candidate skill | Proficiency and years only if the candidate supplied them; evidence links; last used |
| Project | Contribution, technologies, outcomes, confidentiality |
| Certification / publication / language / award | Credential and recognition records |
| Preference | Target roles, locations, work arrangement |

A skill on a candidate is a claim. The claim points at evidence and at the employment or project that used it.

## Evidence

| Object | Holds |
| --- | --- |
| Candidate document | Uploaded file metadata and object-store key |
| Evidence record | Source type, description, status, optional document or URL |
| Evidence link | Evidence ↔ profile record |

Generated content stores source record ids. It does not duplicate the profile fact as a second master copy. A resume commit stores a snapshot of the wording that was approved.

## Jobs and match

| Object | Holds |
| --- | --- |
| Job opportunity | Company, role, location, URL, raw description, source, capture time |
| Job requirement | Text, normalized skill, required/preferred, importance, source span, confidence, candidate correction |
| Job match | Fit band, timestamp, model/run id |
| Job match detail | Per-requirement status, evidence ids, explanation, confirmation flag |
| Gap question / answer | Question, candidate answer, whether a profile update was approved |
| Job note | Job-specific note that is not a profile fact |

## Resumes and letters

| Object | Holds |
| --- | --- |
| Resume template | Template id, version, ATS flags |
| Resume version | Type, template, length, content JSON, source job, generation metadata, lock set |
| Resume section | Ordered sections inside the content JSON |
| Cover letter version | Grounded letter text and source ids |
| Application answer | Question, constraints, proposed and approved text |

## Applications

| Object | Holds |
| --- | --- |
| Application | Job, status, dates, resume commit, letter version |
| Application activity | Status changes and notes |
| Interview stage | When the candidate records one |

## Extension (Phase 3)

| Object | Holds |
| --- | --- |
| Extension installation | Paired browser instance, created at, last seen, revoked at |
| Site adapter metadata | Supported host patterns and adapter version |

## Audit and AI

| Object | Holds |
| --- | --- |
| Audit event | Actor, action, resource ids, timestamp. No resume bodies. |
| AI generation run | Provider, model, prompt-template version, job class, token counts, estimated cost. Prompt text is not retained by default. |
| Usage ledger | Per-account AI spend, same idea as Ideate’s workspace ledger |

## Rules

- One account, one master profile in v1.
- Resume versions snapshot presentation. They do not become a second profile.
- Imported and AI-suggested records cannot support generation until confirmed.
- Private records are omitted from document JSON and extension payloads.
- Soft delete only where retention requires it. Account deletion honors the deletion request.
- Optimistic locking on profile and resume edits.
