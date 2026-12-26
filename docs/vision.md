# Vision

## The sentence

**One career, stored once, told truthfully for each job.**

CareerFolio is a structured professional profile with an evidence trail. Resumes, cover letters, and application answers are generated views of that profile. They are not a second copy of the candidate’s life.

## The category error to avoid

The mistake would be to build a visual resume editor.

Resume builders optimize layout. Job boards optimize listings. Chat assistants optimize the next paragraph. CareerFolio optimizes **reusable, evidence-aware career facts** and the job-specific documents those facts can honestly support.

| Most tools start from | CareerFolio starts from |
| --- | --- |
| Here is a blank resume. Help me fill the page. | Here is my career. Help me keep it complete and true. |
| Rewrite this resume for this posting. | Match this job to the facts I already confirmed. |
| Autofill the form and submit. | Propose values. I review, fill, and submit. |
| The AI wrote a stronger bullet. | This bullet is supported by these profile records. |

## Git for a career

CareerFolio is to a career what Git is to software.

The master profile is the repository of facts. A resume version is a commit of presentation: selected records, wording, template, and length, frozen so an application can point at the exact document that was used. The master profile does not silently change because a resume was generated.

That applies equally to:

- a graduate with internships and academic projects
- an experienced professional applying to several role families
- a senior leader who needs a concise resume and a longer CV

## Facts as the unit of computation

Traditional resume software stores:

```text
Resume file
    ↓
Sections
    ↓
Free text
```

CareerFolio stores:

```text
Candidate profile
    → Contact, summary, education, employment, skills, projects
    → Certifications, publications, languages, preferences
    → Evidence and provenance on material claims
            ↓
Job opportunity + extracted requirements
            ↓
Match, gaps, clarification
            ↓
Resume version / letter / answer  (grounded, reviewable, exportable)
            ↓
Application record  (status, documents used, outcome)
```

AI reasons over those records. It does not own them.

## What makes it different

- **Profile-centric** rather than document-centric
- **Evidence-aware** rather than keyword-aware
- **Versioned presentation** rather than one living resume file
- **Grounded generation** rather than impressive prose
- **Candidate approval** before a fact enters the master profile, and before a form is filled
- **Honest matching** — missing evidence is not the same as confirmed absence
- **Manual submit** — the product never claims an application was sent because a form was filled

## The four layers of the product

```text
CANDIDATE
Graduate / Experienced professional / Executive
        ↓
CAREERFOLIO WEB + EXTENSION
Profile • Jobs • Resume studio • Applications • Settings
        ↓
STRUCTURED CAREER STORE
Facts • Evidence • Jobs • Versions • Audit
        ↓
GROUNDED AI + DOCUMENT RENDERER
Extract • Match • Compose • Validate • PDF / DOCX
```

The profile is the data structure. Evidence is the epistemic layer. AI is the drafting layer. Versioning is the historical layer. The workspace is the environment in which a candidate pursues jobs without rewriting their life each time.

## Naming

**CareerFolio** is the working product name. The repository is `resume-folio`.

For product copy, UI chrome, and docs, use **CareerFolio**. The proposal’s working name is adopted unless a later naming pass replaces it.

## Platform

CareerFolio is a sibling of Ideate. Same Angular 22 PWA shell, same MoneyTree / `@ideate/ui` chrome, same Java 25 API generation, same Postgres host, same Proxmox LXC pattern, same Google and personal Microsoft sign-in. It does not copy Ideate’s idea graph, talk tree, or ngDiagram canvas. The centre of this shell is the career profile, the job, and the resume.
