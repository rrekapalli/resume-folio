# Roadmap

Build order for the first implementation. Docs in this folder are the contract. The proposal’s milestones A–E are kept and aligned to the Ideate platform.

## Milestone 0 — Foundation

- Copy Ideate shell, `@ideate/ui` chrome, Java 25 service layout, and deploy scripts.
- Identity tables, Google and personal Microsoft sign-in, preferences.
- Empty CareerFolio destinations in the shell.
- Database `careerfolio` on `pg18`.
- Proxmox VMIDs 7501/7502 when the first deploy is requested.

Done when a signed-in candidate sees Home, Profile, Jobs, Resumes, Applications, and Settings, with no career data yet.

## Milestone A — Usable profile

- Persona onboarding.
- Contact, summary, education, employment, skills, projects.
- Provenance states, privacy flags, completeness.
- Evidence and document upload.
- Certifications, publications, languages.

Done when [features/master-profile.md](./features/master-profile.md) acceptance holds.

## Milestone B — Resume builder

- Resume content JSON.
- Templates: ATS, modern, technical, executive, graduate.
- Manual composition, edit, lock, version history.
- Preview, PDF, DOCX.
- Selectable text and reading-order checks.

Done when a candidate can export a truthful resume composed from the profile, without AI.

## Milestone C — AI job customization

- AI consent and provider settings.
- Paste a job description; structured extraction; candidate correction.
- Match, fit band, evidence, gap questions.
- Grounded resume generation and claim validation.
- Cover letters and application answers.
- Resume import (PDF/DOCX) with review, if not already in A.
- Job file upload; URL fetch with honest failure.

Done when [use-cases/first-application.md](./use-cases/first-application.md) web walk holds.

## Milestone D — Application tracker

- Application records, statuses, activity.
- Resume and letter association.
- Notes, interviews, follow-ups.
- List view; Kanban if time remains in the milestone.

Done when export does not mark `APPLIED`, and the candidate can record the real outcome.

## Milestone E — Browser extension

- Manifest V3, pairing, side panel.
- Detection, mapping, approved fill, skip report.
- AI answers with approval.
- Compatibility matrix for the first sites.

Done when [features/browser-extension.md](./features/browser-extension.md) acceptance holds.

## Later (Phase 4)

- More site adapters
- Interview preparation
- Career progression insights
- Additional languages and regional formats
- Academic CV
- Optional premium cloud providers
- Team, university, placement-cell, or coach tenants
- Paid plans and checkout

## First public web release

Milestones 0–D. The extension is a separately tested capability after that release.

## Quality bar

The important metric is whether generated claims are supported by candidate evidence. Extraction accuracy, unsupported-claim rate, export success, and cross-account isolation are release gates. Interview rates are not treated as proof that AI caused an outcome.
