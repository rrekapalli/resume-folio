# Personas

Personas are **lenses**, not products. Walks for each lens live in [use-cases/](./use-cases/README.md).

The profile schema, evidence model, job matcher, and resume renderer stay the same. What changes is the **default resume type**, which sections the studio offers first, and how completeness is scored.

A persona is **required** during onboarding, after the first successful sign-in. It is chosen from a dropdown. Nothing is pre-selected. Sign-in itself does not ask for a persona.

The persona can be changed later in Settings. Changing it does not rewrite profile records. It changes defaults: graduate template versus executive template, whether academic projects sit above employment, whether a CV length is offered.

Personas must never fork the schema.

## Onboarding

```text
Sign in (Google or personal Microsoft)
  → account created on first success
  → no persona yet

Onboarding
  → Persona  (required dropdown, no default)
  → Create profile manually, or import a resume
  → Open Profile
```

The onboarding form cannot be submitted until a persona is chosen. There is no implied “General” lens.

Suggested copy:

> Which lens fits this search? You must choose one. You can change it later.

## Catalog

| Persona | Objective | Default question the home asks | Success |
| --- | --- | --- | --- |
| Graduate / early career | Translate education and projects into job evidence | What have I done that this role can use? | A complete early-career profile; academic work described without invented jobs |
| Experienced professional | Reuse a full history with different emphasis | Which records should this job see? | Several truthful resumes from one profile |
| Senior professional / executive | Show leadership, scope, and selected impact | What should a concise resume keep, and what belongs on a longer CV? | Executive resume now; academic or board CV later from the same facts |

The proposal’s three primary personas are adopted as the v1 catalog. A career coach, placement cell, or university admin is a later tenant role, not a fourth candidate persona.

## Same workflow, different defaults

The user’s loop does not change:

```text
PROFILE → JOB → MATCH → DRAFT → REVIEW → EXPORT / APPLY → TRACK
```

| Step | Graduate | Experienced | Executive |
| --- | --- | --- | --- |
| Profile | Education, internships, projects, certifications | Employment, skills, projects, achievements | Leadership scope, selected roles, board/advisory, impact |
| Completeness | Education and at least one project or internship | Employment dates, responsibilities, and skills with evidence | Scope, outcomes, and a current headline |
| Resume type default | Graduate / entry-level | Hybrid or chronological | Executive |
| Length default | One page | One or two pages | Two pages; CV later |
| Gap questions | Project outcomes, tools used, internship scope | Missing metrics, team size, skill last-used | Business impact, P&L or org size when the candidate chooses to state them |
| Studio emphasis | Projects and education above a short employment list | Selected jobs and projects for this posting | Selected leadership history; older roles compressed |

A graduate can still add employment. An executive can still generate a technical resume. Persona only chooses the default path through the same rooms.

## What a persona actually changes

| Surface | How the persona weights it |
| --- | --- |
| Language | “Add a project” / “Add a role” / “Add a leadership outcome” |
| Home hero | Completeness for this lens, then recent jobs |
| Profile section order | Education and projects first / Employment first / Summary and leadership first |
| Resume studio defaults | Graduate template / Hybrid / Executive |
| Match explanation | Coursework and projects count as evidence / Roles and outcomes / Scope and impact |
| Templates offered first | Graduate, ATS / ATS, modern, technical / Executive, ATS |

A graduate can still open the executive template. Persona is a default configuration, not a feature flag that hides records.

## Persona versus job

Keep these separate.

| | Persona | Job opportunity |
| --- | --- | --- |
| Lifetime | Account (set at onboarding, changeable) | One posting the candidate is pursuing |
| Question it answers | What kind of career am I presenting? | What does this employer ask for? |
| Example | This account is Graduate | This posting is a Java backend role |

A graduate applying to a senior-sounding internship is still a graduate. The job matcher still runs against the same profile.

## One profile

v1 has one master profile per account. Resume variants are versions, not extra profiles.

The proposal asked whether one account should store a technical profile and a management profile. The v1 answer is: one profile, many resume versions, each version selecting which records and which summary to show. A second master profile is an open question in [open-questions.md](./open-questions.md).

## What not to do

- Do not assign a persona at the OAuth screen.
- Do not pre-select a persona in the onboarding dropdown.
- Do not ship a Graduate app and an Executive app.
- Do not hide Employment from Graduates or Projects from Executives.
- Do not treat persona as a paid plan.
- Do not create a second master profile when the candidate generates a resume.
