# Product brief

**Product:** CareerFolio  
**Status:** proposed; docs are the starting point for the first build  
**Client:** Angular 22 PWA (web; desktop/tablet), same generation as Ideate  
**Backend:** Java 25 / Spring Boot 4 modular monolith  
**Deploy:** Proxmox LXCs, cloned from the MoneyTree templates Ideate uses  
**Source proposal:** [CareerFolio_Detailed_Project_Specification.md](./proposals/CareerFolio_Detailed_Project_Specification.md)

## Problem

A candidate keeps career history in old resume files, LinkedIn, certificates, and memory. Each new job starts another rewrite. Keyword tools reward stuffing. Generative tools invent metrics. Application forms ask the same questions again. Nothing holds one verified profile, shows how it maps to a job, and produces a document the candidate can stand behind.

## Product

**CareerFolio** is a multi-tenant Angular SaaS workspace where a person maintains one structured career profile and reuses it across job opportunities.

The candidate records personal details, education, employment, skills, projects, certifications, achievements, publications, preferences, and supporting evidence once. For each job, CareerFolio extracts requirements, matches them to verified profile records, asks when evidence is incomplete, and generates a tailored resume and supporting application content. A later Chrome/Edge extension can map application-form fields and fill them after approval. The candidate reviews and submits.

CareerFolio is not a visual resume editor. The core asset is the profile.

## Users and personas

The profile schema stays the same. What changes is which records are emphasized and which resume type is the default.

Personas are chosen from a **required dropdown** when the candidate first completes onboarding. Nothing is pre-selected. The persona can be changed later. Details are in [personas.md](./personas.md). Narrative use cases are in [use-cases/](./use-cases/README.md).

| Persona | Entry point | Success looks like |
| --- | --- | --- |
| Graduate / early career | Education, internships, academic projects | Job-relevant evidence drawn from academic work, without invented employment |
| Experienced professional | Several employers, projects, and skills | Different emphasis per role family, without rewriting history |
| Senior professional / executive | Leadership scope, business impact, selected history | A concise resume and, later, a longer CV from the same facts |

One account holds **one master profile**. Multiple resume variants, headlines, and summaries are presentation, not a second career. Team, university, and coach accounts are Phase 4.

## Main journey

1. Sign in with Google or a personal Microsoft account.
2. Choose a persona and create the master profile, or import an existing resume.
3. Review extracted data and correct errors before it becomes confirmed profile data.
4. Add missing experience, achievements, skills, and evidence.
5. Add a job by paste (Phase 2 also URL or file).
6. Review extracted requirements.
7. Read the match, the evidence, and the clarification questions.
8. Generate a tailored resume and optional cover letter.
9. Edit and approve the generated content.
10. Export PDF or DOCX, or open the job website.
11. Later: use the extension to assist with application fields.
12. Review the completed form and submit it manually.
13. Track application status and outcomes.

## UX principles

- Candidate facts are stored once. Job-specific presentation is generated separately.
- AI suggestions stay visually distinct from verified profile facts.
- Generating a resume never silently overwrites the master profile.
- Important claims show their source records wherever practical.
- Sensitive or consequential autofill waits for candidate approval.
- Manual editing is available at every important step.
- An unsupported site or field is reported as unsupported.

## What the first usable release includes

Phase 1 plus the Phase 2 job loop, because a profile without a job-specific resume is only half the product. The extension follows as a separately tested capability.

- Google or personal Microsoft sign-in, session, export, and deletion
- Structured master profile with provenance states
- Evidence and document upload
- Resume templates, manual editing, version history, PDF and DOCX
- Pasted job description, structured extraction, match, gaps
- Grounded resume generation, cover letter, and application answers
- Application tracker

Import from PDF/DOCX, job URL fetch, and the browser extension are specified and sequenced in [roadmap.md](./roadmap.md).

## Non-goals

- Automatically submitting applications
- Bypassing CAPTCHAs, MFA, bot detection, access controls, or website restrictions
- Scraping job portals at scale or circumventing their terms
- Guaranteeing interviews, offers, ATS rankings, or recruiter responses
- Inventing qualifications, employers, dates, achievements, or experience
- Replacing an employer applicant tracking system
- Legal, immigration, or licensing determinations
- Ideate’s idea graph, talk tree, or ngDiagram canvas
- A CareerFolio password, or reuse of Ideate, BizMod, JurisFolio, or Recfile OAuth client ids

## Words

| Word | Meaning |
| --- | --- |
| CareerFolio | The product. Repo name: `resume-folio`. |
| Master profile | The candidate’s structured career facts. One per account in v1. |
| Record | One education, employment, skill, project, or similar row. |
| Evidence | A source that supports a claim: upload, link, confirmation, or imported document. |
| Job opportunity | A captured posting: company, role, description, extracted requirements. |
| Resume version | A frozen, editable presentation of selected profile facts for one purpose. |
| Application | A tracked pursuit of one job, pointing at the resume version used. |
| Persona | Graduate, experienced, or executive lens. Weights defaults. Does not fork the schema. |
| Extension installation | A paired Chrome or Edge instance. Phase 3. |

## Platform notes

- **Angular 22 PWA.** Desktop/laptop first; tablet supported. Phone authoring is not v1. Installable; not offline-first.
- **v1: single candidate.** One account, one master profile, many jobs, many resume versions.
- Visual chrome follows Ideate, which follows MoneyTree: tokens, appearance, header/footer, icon rails, drawers. See [workspace-ui.md](./workspace-ui.md).
- Sign-in is Google or a personal Microsoft account. See [authentication.md](./authentication.md).
- LLMs are selectable backends behind the Java API. Keys stay on the server. See [java-backend-ai.md](./java-backend-ai.md).
- Lab hosting is Proxmox on the same tailnet as Ideate. See [deployment-proxmox.md](./deployment-proxmox.md).
