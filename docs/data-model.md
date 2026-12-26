# Data model

Logical model for PostgreSQL 18 on `pg18`. Exact columns, constraints, and indexes are finalized in migrations. Names below are the starting set. Ideate’s `account` / `account_identity` / `preferences` pattern is reused for sign-in; career tables are CareerFolio’s own.

Database name: `careerfolio`. No Apache AGE. pgvector is optional and added only after an embedding model and dimensionality are chosen.

## Identity (Ideate pattern)

| Table | Purpose |
| --- | --- |
| `account` | Login identity, persona, status, consent |
| `account_identity` | Provider subject (Google or Microsoft) bound to the account |
| `preferences` | One JSON document per account: appearance, drawer chrome, last destination |
| `auth_login_code` | One-time exchange code after OIDC |
| `refresh_token` | Rotating refresh tokens |

## Profile

| Table | Purpose |
| --- | --- |
| `candidate_profile` | Core profile row, one per account |
| `candidate_contact` | Contact methods |
| `candidate_link` | LinkedIn, portfolio, GitHub, other links |
| `professional_summary` | Headlines and summaries |
| `education` | Education history |
| `employment` | Employment history |
| `employment_responsibility` | Responsibilities by employment |
| `employment_achievement` | Achievements and measurable outcomes |
| `skill` | Canonical skill catalog |
| `candidate_skill` | Skill claims and evidence |
| `certification` | Credentials and licenses |
| `project` | Projects and contributions |
| `project_skill` | Project-to-skill mapping |
| `achievement` | General achievements and awards |
| `publication` | Publications and patents |
| `language_proficiency` | Languages |
| `candidate_preference` | Job and location preferences |
| `candidate_document` | Uploaded source documents |
| `evidence_record` | Provenance for claims |
| `evidence_link` | Evidence to profile records |

## Jobs, resumes, applications

| Table | Purpose |
| --- | --- |
| `job_opportunity` | Captured jobs |
| `job_requirement` | Extracted requirements |
| `job_match` | Match result |
| `job_match_detail` | Requirement-level evidence |
| `gap_question` | Clarifying questions and answers |
| `resume_template` | Template metadata and version |
| `resume_repo` | Named resume lineage, optional job |
| `resume_branch` | Named line of commits |
| `resume_commit` | Immutable resume snapshot |
| `resume_draft` | Working tree; not a version |
| `resume_version` | View over `resume_commit` for older notes |
| `cover_letter_version` | Letters |
| `application` | Tracking |
| `application_answer` | Questions and answers |
| `application_activity` | Status and activity history |

## Extension, audit, AI

| Table | Purpose |
| --- | --- |
| `extension_installation` | Paired extensions |
| `extension_site_adapter` | Supported adapter metadata |
| `audit_event` | Security and important user actions |
| `ai_generation_run` | Model, prompt version, generation metadata |
| `usage_event` | Tokens and estimated cost per account |
| `background_job` | Import, analysis, generation, render |

## Design rules

- UUID primary keys for externally exposed resources.
- `account_id` on every candidate-owned record. Enforce authorization in the service and with row constraints.
- Foreign keys and uniqueness where a candidate cannot have two current employments marked current without an explicit overlap flag.
- Dates as dates; timestamps in UTC.
- Source URLs as data.
- Do not store duplicate copies of profile facts in every resume. Store the generated snapshot and source references.
- Version generated content and template definitions.
- Optimistic locking / version columns for concurrent edits.

## Suggested indexes

- `candidate_profile(account_id)`
- `employment(profile_id, start_date, end_date)`
- `candidate_skill(profile_id, skill_id)`
- `job_opportunity(account_id, created_at)`
- `job_requirement(job_opportunity_id, requirement_type)`
- `job_match(account_id, job_opportunity_id)`
- `resume_version(account_id, job_opportunity_id, created_at)`
- `application(account_id, status, updated_at)`
- `evidence_record(account_id, created_at)`

Add vector indexes only after measuring retrieval workloads.

## Migrations

SQL files applied by the deploy script, the way Ideate applies `database-migrations/`. First migration creates identity tables and the empty profile row on account creation.
