# First application

**Persona:** any  
**Phases:** 1 and 2 on the web; Phase 3 adds the extension  
**Features:** [job analysis](../features/job-analysis.md), [application tracking](../features/application-tracking.md), [browser extension](../features/browser-extension.md)

This is the happy path from a pasted posting to a tracked application. It is the acceptance walk for the first public web release. The extension is the same walk with form help, and it still ends with a manual submit.

## Walk (web, first public release)

1. The candidate signs in and already has a confirmed master profile.
2. They paste a job description. CareerFolio stores company, role, location, source, capture time, and the raw text.
3. Analysis extracts requirements. Each requirement keeps the source passage. The candidate corrects a preferred skill that was marked required.
4. Match shows a fit band (strong, moderate, limited, or insufficient evidence), requirement-level evidence, and gaps. A numeric score is not shown as a hiring probability.
5. Gap questions appear only where evidence is incomplete. Answers stay on the job until the candidate approves a profile update.
6. Resume studio builds a content plan from selected records, generates wording, validates claims, and opens a draft. Unsupported claims are flagged.
7. The candidate edits, saves a new resume version, and exports PDF.
8. An application is created in `READY_TO_APPLY`, pointing at that resume version.
9. The candidate submits on the employer site and marks `APPLIED`. CareerFolio does not infer submission from an export.

## Walk (with the extension, Phase 3)

After step 8, the candidate opens the employer application page and the CareerFolio side panel.

1. The extension activates on an explicit action.
2. It lists detected fields and proposed mappings.
3. The candidate reviews values, including any AI-suggested answer to a free-text question.
4. They fill selected fields. The extension never clicks Submit.
5. Sensitive declarations (work authorization, salary, demographic, consent) stay candidate-completed or require field-level approval with clear context.
6. The candidate reviews the page and submits. Only then do they mark the application `APPLIED`.

## Failure paths the walk must survive

| Failure | What the candidate sees |
| --- | --- |
| Pasted text is empty or too short | The job is not saved as analyzed. |
| URL cannot be fetched | Honest inaccessible-URL message. Paste or upload instead. |
| Profile lacks evidence for a required skill | Gap question. No invented skill. |
| Generation produces an unsupported claim | The draft flags it. Export waits until the candidate edits or removes it, or accepts a documented exception. |
| Extension sees an unsupported control | The field is listed as skipped. Manual fill remains. |
| Extension token expired | Pair again from Settings. No fill. |

## Definition of done for this walk

A candidate can maintain professional information once, see how it maps to a job, generate an accurate tailored resume, export it, and track the application — without the product submitting the form or inventing a claim.
