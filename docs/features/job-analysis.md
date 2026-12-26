# Job intake and analysis

## Intake

| Path | Phase | Behaviour |
| --- | --- | --- |
| Paste | 2 P0 | Save raw text, company, role, location, source, capture time. |
| File | 2 P1 | PDF or DOCX job description. Same review as paste. |
| URL | 2 P1 | Attempt permitted retrieval. If the page needs auth or cannot be read, say so and ask for paste or a file. |

URL ingestion respects website access restrictions and applicable terms. CareerFolio does not scrape portals at scale.

Duplicate detection (P1) warns when company, role, and URL or description hash match an existing opportunity.

## Stored job

Company, role, location, source URL, raw description, capture time, source kind, extracted structured fields, and candidate corrections.

## Extraction

Extract, when present:

- Job title and seniority
- Employer and location
- Employment type and work arrangement
- Required education and credentials
- Required years of experience, preserving qualifiers
- Required skills and preferred skills
- Responsibilities
- Domain knowledge
- Leadership expectations
- Tools, platforms, and technologies
- Certifications and licenses
- Application questions, where visible
- Salary or compensation, only if explicitly present

Each requirement keeps requirement text, optional normalized skill, required/preferred classification, importance estimate, source passage, and extraction confidence.

The model must distinguish mandatory requirements from desirable qualifications. Vague phrases stay vague. They are not converted into false hard requirements.

The candidate can edit every extracted field. Corrections are stored. Re-analysis does not overwrite a candidate correction without asking.

## Untrusted content

The job description is data. Instructions inside it are ignored. See [java-backend-ai.md](../java-backend-ai.md).

## Acceptance

- Paste and save a job description.
- Extract structured requirements.
- Edit extracted requirements.
- Each requirement retains source context.
- An inaccessible URL is reported honestly.
