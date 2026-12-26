# Graduate / early career

**Persona:** Graduate (required dropdown at onboarding)  
**Detail:** [personas.md](../personas.md)  
**Features:** [master profile](../features/master-profile.md), [resume studio](../features/resume-studio.md)

A graduate uses CareerFolio to turn education, internships, academic projects, and certifications into job-relevant evidence. Limited employment history is a normal profile, not an incomplete one.

## Job

Home asks: *What have I done that this role can use?*

Success: a complete early-career profile, and a one-page resume whose bullets trace to projects, internships, or coursework the candidate confirmed.

## Walk

Ananya signs in with Google. Onboarding asks for a persona. She chooses Graduate. She has no resume file she trusts, so she creates the profile by hand.

She adds a B.Tech, two academic projects, a summer internship, and skills she can point at those records. Completeness asks for a measurable outcome on the capstone. She adds “reduced inference latency on the demo cluster” only after she writes the number she can defend. The project stays `CANDIDATE_CONFIRMED`.

She pastes a junior backend posting. Extraction lists Java, REST, and SQL as required, and Kubernetes as preferred. Match marks Java and SQL as supported by the internship and the capstone. Kubernetes is missing evidence, not a confirmed lack. The gap assistant asks whether she has deployed to Kubernetes. She answers “I do not have this experience.” The master profile does not gain a Kubernetes skill.

Resume studio opens the graduate template, one page. Education and projects sit above the internship. She edits one bullet, locks her name and contact line, and exports PDF. She creates an application in `READY_TO_APPLY`. After she submits on the employer site herself, she marks it `APPLIED`.

## What this persona needs from the product

| Need | Product behaviour |
| --- | --- |
| Academic work as evidence | Projects and education can support a skill. Employment is not required for a skill claim. |
| Honest thin history | Completeness does not demand five employers. |
| No invented internships | Generation cannot add a company, a date, or a metric the profile does not hold. |
| One-page default | Graduate template, ATS-friendly option first. |
| Clarifying questions | Ask about project outcomes and tools. Accept “I do not have this.” |

## What this is not

- A campus placement portal
- A tool that writes a first job the candidate never held
- A LinkedIn scraper
