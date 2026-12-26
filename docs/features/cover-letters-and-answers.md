# Cover letters and application answers

Generate from the job description, the candidate profile, the selected resume version, candidate-provided motivation or preferences, and employer details that are actually available.

## Outputs

- Cover letter
- Short application statement
- “Why this company?”
- “Why this role?”
- Project or achievement narrative
- Leadership example
- Skills and experience response
- Candidate-defined application questions

## Rules for each answer

- Grounded in candidate facts
- No unsupported company claims
- Respect word or character limits
- Offer concise and expanded variants where useful
- Editable and candidate-approved
- Retain references to supporting profile records internally

If the product does not have a real employer fact, the letter does not invent one. “I admire your culture of innovation” without a source is not generated as a factual claim.

## Storage

Letters and answers are versioned documents tied to a job and, when used, to an application. They do not write back to the master profile.

## Acceptance

- Generate a cover letter for a job with a selected resume version.
- Edit and save.
- Respect a stated word limit.
- Flag a sentence that has no supporting profile record.
