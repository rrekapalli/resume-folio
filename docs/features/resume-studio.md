# Resume studio

Content generation is separate from visual rendering. Resume content is a Git-style repository. The master profile stays the fact store. Resume wording, section choice, template, and length live in immutable commits.

## Model

- **Resume repo**: one named lineage, optionally tied to a job.
- **Working tree**: unsaved studio edits. A draft is not a version.
- **Commit**: immutable snapshot of content JSON, template, length, locks, source-record ids, and generation metadata. Each Save creates a new commit. History is never rewritten.
- **Branch**: named line of commits. Default branch `main`. Create a branch from any commit.
- **HEAD**: tip of the active branch, or a detached historical commit opened read-only.
- **History**: explore message, time, parent, branch, job, and AI vs manual.
- **Compare**: diff any two commits.
- **Checkout**: open a historical commit. Editing requires branching, or an explicit continue-from-here commit on the current branch.
- **Restore**: writes a new commit whose content matches an older commit. Later history stays.
- **Merge**: fast-forward, or take one branch tip as a new commit on the target. A three-way conflict editor is out of v1.
- **Share / use**: export, application binding, letter grounding, and extension upload take a commit id.

Cover letters stay linearly versioned in v1.

## Phase 1 — manual composition

The candidate selects records from the master profile, orders sections, edits wording, picks a template and length, previews, commits, and exports. AI generation is Phase 2. The content model and renderer ship in Phase 1 so generation has a place to land.

## Phase 2 — grounded generation

Pipeline:

1. Select profile and job opportunity.
2. Select resume type, template, length, and optional sections.
3. Retrieve relevant profile records and evidence.
4. Build a structured content plan.
5. Generate job-specific wording using grounded facts.
6. Validate every material claim against source records.
7. Run formatting and consistency checks.
8. Present a reviewable draft.
9. Write a new commit on the active branch.
10. Render PDF and DOCX from that commit.

## Resume types

Chronological, skills-based/functional, hybrid, graduate/entry-level, technical, executive. Academic CV is Phase 4.

## Templates

| Template | Intent |
| --- | --- |
| ATS-friendly | Single column, standard headings, selectable text, no tables or text boxes |
| Modern professional | Stronger visual hierarchy; still selectable text |
| Executive | Concise leadership layout |
| Technical / engineering | Skills and projects prominent |
| Graduate | Education and projects first |

## Rendering

- Preview before export
- PDF text remains selectable
- DOCX and PDF extraction tests check reading order
- Export requires a commit id
- Unsupported claims block export

## Acceptance

- Compose a truthful resume from the profile with no model call.
- Walk commit history and branch from an older commit without losing later history.
- Restore adds a commit.
- Export readable, selectable PDF and DOCX from a chosen commit.
- Trace a generated claim to profile records and flag unsupported claims.
