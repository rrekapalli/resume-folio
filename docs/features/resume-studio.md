# Resume studio

Content generation is separate from visual rendering. Resume content is a versioned JSON document. Templates are separate. The same content model renders through different templates to PDF and DOCX.

## Phase 1 — manual composition

The candidate selects records from the master profile, orders sections, edits wording, picks a template and length, previews, saves a version, and exports. AI generation is Phase 2. The content model and renderer ship in Phase 1 so generation has a place to land.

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
9. Save a new resume version.
10. Render PDF and DOCX.

## Resume types

Chronological, skills-based/functional, hybrid, graduate/entry-level, technical, executive. Academic CV is Phase 4.

Persona chooses the default type. The candidate can pick another.

## Candidate controls

- Include or exclude sections
- Reorder sections
- Choose relevant jobs and projects
- One-page, two-page, or flexible length
- Edit generated bullets
- Lock text that must not be changed
- Compare versions
- Restore a previous version

## Truthfulness

- No invented employers, dates, qualifications, certifications, metrics, or responsibilities
- No unsupported claims of expertise
- No inflated years of experience
- No implied degree equivalence
- No fabricated project outcomes
- Preserve uncertainty when source data is incomplete
- Flag contradictions such as overlapping employment dates or inconsistent titles
- Ask before adding inferred details to the master profile

## Templates

| Template | Intent |
| --- | --- |
| ATS-friendly | Single column, standard headings, selectable text, no tables or text boxes |
| Modern professional | Stronger visual hierarchy; still selectable text |
| Executive | Concise leadership layout |
| Technical / engineering | Skills and projects prominent |
| Graduate | Education and projects first |

ATS-friendly defaults: standard headings, readable fonts, consistent dates, contact details as text. The product does not promise that a template will pass every ATS.

## Rendering

- Preview before export
- Stable document version and generation metadata
- PDF text remains selectable
- DOCX and PDF extraction tests check reading order
- Renderer failures are visible; the JSON version remains

## Acceptance

- Generate or compose a job-specific resume.
- Select template and sections.
- Trace a generated claim to profile records.
- Flag unsupported claims.
- Edit and save a new version.
- Export readable, selectable PDF and DOCX.
