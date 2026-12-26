# Features

This is the catalog. Phase 1 is the profile and resume foundation. Phase 2 is job intelligence and the application tracker. Phase 3 is the browser extension. Phase 4 is expansion. Priority labels match the proposal: **P0** first usable release, **P1** follow-on, **P2** later.

The first public web release includes Phase 1 and Phase 2. Phase 3 ships only after that walk is trustworthy. Detail for each area lives in [features/](./features/README.md).

Status for every row today: **planned**. Nothing is built yet.

## Identity and account

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| AUTH-001 | Google or personal Microsoft sign-in; account on first success | 1 | P0 | Same flow as Ideate. No CareerFolio password. See [authentication.md](./authentication.md). |
| AUTH-002 | Session, refresh, logout | 1 | P0 | HttpOnly cookies. |
| AUTH-003 | Additional OIDC providers | 4 | P1 | Not v1. |
| AUTH-004 | Account export and deletion | 1 | P0 | Profile, documents, generated files. |
| AUTH-005 | MFA | 1 | P1 | Inherited from Google or Microsoft. CareerFolio does not add a second factor of its own in v1. |
| AUTH-006 | Active sessions and connected extensions | 3 | P1 | Extension list ships with Phase 3. |
| AUTH-007 | Consent for AI processing and extension access | 1 | P0 | Required before the first model call. |

## Master profile

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| PROF-001 | Personal and contact information | 1 | P0 | |
| PROF-002 | Headline and summary | 1 | P0 | |
| PROF-003 | Education | 1 | P0 | |
| PROF-004 | Employment, dates, responsibilities | 1 | P0 | Responsibilities stay separate from achievements. |
| PROF-005 | Skills with category, proficiency, evidence | 1 | P0 | Years and proficiency are candidate-supplied. |
| PROF-006 | Projects, contributions, outcomes | 1 | P0 | |
| PROF-007 | Certifications, licenses, awards, publications, languages | 1 | P1 | Schema in Phase 1; UI can follow immediately after core sections. |
| PROF-008 | Career preferences | 2 | P1 | Used in match for location and work arrangement. |
| PROF-009 | Multiple summaries and headlines | 1 | P1 | Presentation variants on one profile. |
| PROF-010 | Provenance state on records | 1 | P0 | Candidate-entered, imported, AI-suggested, verified. |
| PROF-011 | Private or excluded from documents | 1 | P0 | |
| PROF-012 | Completeness and missing information | 1 | P1 | Weighted by persona. |
| PROF-013 | Resume import with review | 1 | P1 | PDF and DOCX. Extracted rows stay proposed until confirmed. |
| PROF-014 | Custom fields | 4 | P2 | |

## Evidence

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| EVD-001 | Evidence records linked to claims | 1 | P0 | |
| EVD-002 | Source type, description, time, file or link | 1 | P0 | |
| EVD-003 | Status: unverified, candidate confirmed, document supported | 1 | P0 | The product does not claim independent authentication. |
| EVD-004 | Generated content retains source record ids | 2 | P0 | |
| EVD-005 | Candidate can inspect and correct source data | 1 | P0 | |

## Jobs, match, and gaps

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| JOB-001 | Paste a job description | 2 | P0 | First intake path. |
| JOB-002 | Upload a job description file | 2 | P1 | |
| JOB-003 | Job URL fetch when permitted | 2 | P1 | Inaccessible URLs are reported honestly. |
| JOB-004 | Manual correction of extracted job details | 2 | P0 | |
| JOB-005 | Store company, role, location, URL, description | 2 | P0 | |
| JOB-006 | Duplicate job detection | 2 | P1 | |
| JOB-007 | Capture time and source | 2 | P0 | |
| JOB-008 | Honest inaccessible URL | 2 | P0 | |
| JOB-009 | Structured requirement extraction | 2 | P0 | Required vs preferred; source span; confidence. |
| JOB-010 | Candidate-job match with evidence | 2 | P0 | Fit band, not a hiring probability. |
| JOB-011 | Gap questions | 2 | P0 | No invented facts. Answers stay on the job until profile approval. |

## Resume, letters, and rendering

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| RES-001 | Resume content JSON, separate from template | 1 | P0 | |
| RES-002 | Chronological, functional, hybrid, graduate, technical, executive | 1 | P0 | Academic CV is Phase 4. |
| RES-003 | Section include, exclude, reorder; record selection | 1 | P0 | |
| RES-004 | Length target: one page, two pages, flexible | 1 | P0 | |
| RES-005 | Edit bullets; lock text | 1 | P0 | |
| RES-006 | Version history, compare, restore | 1 | P0 | |
| RES-007 | Grounded generation from profile + job | 2 | P0 | Phase 1 studio is manual composition from the profile. |
| RES-008 | Claim validation against source records | 2 | P0 | |
| RES-009 | Templates: ATS, modern, executive, technical, graduate | 1 | P0 | |
| RES-010 | Preview, PDF, DOCX | 1 | P0 | Selectable text. ATS-first template avoids tables and multi-column layout. |
| RES-011 | Cover letter and application answers | 2 | P0 | Word limits; concise and expanded variants. |

## Applications

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| APP-001 | Application record and statuses | 2 | P0 | Saved through closed. |
| APP-002 | Resume and letter versions used | 2 | P0 | |
| APP-003 | Answers, notes, contacts, follow-ups, interviews | 2 | P0 | |
| APP-004 | List and Kanban | 2 | P1 | List is P0; Kanban can follow in the same phase. |
| APP-005 | Filling a form does not mark submitted | 2 | P0 | Candidate or a verified integration marks `APPLIED`. |

## Browser extension

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| EXT-001 | Chrome and Edge Manifest V3 | 3 | P0 for Phase 3 | |
| EXT-002 | Pairing with a signed-in account | 3 | P0 for Phase 3 | Short-lived, revocable tokens. |
| EXT-003 | Form detection and field metadata | 3 | P0 for Phase 3 | |
| EXT-004 | Layered field mapping | 3 | P0 for Phase 3 | Deterministic, semantic, then AI. |
| EXT-005 | Candidate-approved autofill | 3 | P0 for Phase 3 | Never auto-submit. |
| EXT-006 | AI answers for free-text questions | 3 | P0 for Phase 3 | Approval required. Sensitive declarations stay manual. |
| EXT-007 | Resume upload assistance | 3 | P1 | Explicit resume-version choice. |
| EXT-008 | Site adapters | 3 | P1 | First portals listed in [open-questions.md](./open-questions.md). |

## Settings, privacy, and operations

| Id | Feature | Phase | Priority | Notes |
| --- | --- | --- | --- | --- |
| SET-001 | Appearance, same Ideate / MoneyTree tokens | 1 | P0 | |
| SET-002 | AI provider and data-processing preferences | 2 | P0 | |
| SET-003 | Privacy and consent | 1 | P0 | |
| SET-004 | Audit of profile, export, extension, and account actions | 1 | P0 | Logs omit resume bodies and form values. |

## Out of the first public web release

- Browser extension
- Interview preparation
- Career progression insights
- Additional languages
- Team, university, or coach tenants
- Paid checkout (plans can be specified later; collecting a fee is not part of the first build)
