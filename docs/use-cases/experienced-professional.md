# Experienced professional

**Persona:** Experienced (required dropdown at onboarding)  
**Detail:** [personas.md](../personas.md)  
**Features:** [job analysis](../features/job-analysis.md), [matching](../features/matching-and-gaps.md), [resume studio](../features/resume-studio.md)

An experienced professional uses CareerFolio to keep several employers, projects, skills, and achievements in one profile, then emphasize different records for different role families.

## Job

Home asks: *Which records should this job see?*

Success: two truthful resumes from one profile, each pointing at the records it used, without rewriting employment history.

## Walk

Rahul signs in with a personal Microsoft account. He chooses Experienced. He imports a PDF resume. Extraction proposes three employers, a skill list, and several bullets. He corrects a job title, splits a responsibility from an achievement, and confirms the import. Unconfirmed extracted rows never become generated claims.

He stores skills with evidence: Java on two employers and a migration project; people leadership on the current role, team size still blank. Completeness asks for team size. He adds it.

He pastes a staff-engineer posting and, later, an engineering-manager posting. The first resume version selects the migration project and recent IC work. The second selects leadership scope and hiring outcomes. Both versions read from the same employment records. Editing a resume bullet does not change the master achievement until he approves “save this wording to the profile.”

Match on the manager role flags missing evidence for “budget ownership.” He adds a note on the job, not a fake budget figure on the profile.

He exports DOCX, applies himself, and tracks the application through `INTERVIEW`.

## What this persona needs from the product

| Need | Product behaviour |
| --- | --- |
| History stored once | Employment, skills, and projects are profile records. Resumes select and word them. |
| Role-family emphasis | Each resume version chooses jobs, projects, and a summary. |
| Responsibility ≠ achievement | The profile keeps those lists separate. Generation cannot promote one to the other without confirmation. |
| Import with review | Extracted rows stay proposed until confirmed. |
| Version used | An application points at the resume version that was exported. |

## What this is not

- A second master profile per role family
- An auto-apply bot
- A guarantee that a tailored resume will pass a named ATS
