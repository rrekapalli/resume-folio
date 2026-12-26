# Master profile

The profile is normalized and editable. It is not a single free-text resume blob.

## Sections

| Section | Required in Phase 1 | Notes |
| --- | --- | --- |
| Personal and contact | Yes | Name, email, phone, location, links. |
| Headline and summary | Yes | Multiple variants allowed (PROF-009). |
| Education | Yes | Institution, qualification, field, dates, academic details. |
| Employment | Yes | See employment record below. |
| Skills | Yes | Category, optional proficiency, evidence links. |
| Projects | Yes | Especially important for the graduate lens. |
| Certifications, licenses, awards, publications, languages | Schema yes; UI immediately after core | PROF-007. |
| Preferences | Phase 2 | Roles, locations, work arrangement. |
| Evidence and documents | Yes | [evidence.md](./evidence.md). |

## Employment record

Each employment record holds employer, optional normalized employer id, title, employment type, location, work arrangement, start and end dates, current-employment flag, department, responsibilities, related projects, technologies, achievements and measurable outcomes, optional leadership scope and team size, optional reason for leaving (private by default), and source evidence with verification state.

Responsibilities and achievements are separate lists. The system does not convert a responsibility into a claimed achievement without candidate confirmation.

## Skills

A skill record holds name, category (technical, domain, functional, leadership, communication, language, or other), optional proficiency, optional years of use, optional last-used date, related employment/project/education/certification records, verification state, and optional synonyms.

Do not infer exact years of experience or proficiency solely from a keyword appearing in a resume.

## Projects

Name, short description, optional organization or client, role, dates, problem, actions and technologies, outcomes and metrics, team scope, related skills, confidentiality flag, supporting evidence.

A confidential project can still support a skill. Generated documents use the disclosable wording the candidate approved.

## Provenance states

Every material record carries one of:

| State | Meaning |
| --- | --- |
| `CANDIDATE_ENTERED` | Typed in the profile UI |
| `IMPORTED` | Proposed from a resume import; not yet confirmed |
| `AI_SUGGESTED` | Proposed by a gap answer or generation; not yet confirmed |
| `CANDIDATE_CONFIRMED` | Candidate accepted the record |
| `DOCUMENT_SUPPORTED` | Linked evidence includes an uploaded document |

Imported and AI-suggested rows cannot support a generated claim until confirmed.

## Privacy flags

A section or a single record can be marked private or excluded from generated documents. Private fields stay in the profile UI. They do not appear in resume JSON, letters, or extension field payloads.

## Completeness

Completeness is a checklist, weighted by persona. It names missing information. It is not a hiring score.

Examples: employment dates missing; skill with no evidence; project with no outcome; executive scope blank.

## Import

Phase 1 P1: upload PDF or DOCX, extract proposed records, show a review screen, save only confirmed rows. Extraction errors are corrected before confirm. The original file is stored as a candidate document and can be linked as evidence.

## Acceptance

- Create, edit, and delete core records.
- Multiple education, employment, skill, and project rows.
- Exclude a record from generated documents.
- Imported data is reviewed before it becomes confirmed.
- Generating a resume does not write back to the profile unless the candidate approves a specific update.
