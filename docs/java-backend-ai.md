# Java backend AI runtime

How the Java 25 API spends tokens and keeps generated claims honest. The profile in Postgres is the memory. Cloud APIs and Ollama are interchangeable inference. The model never owns the career facts.

Stack: [technology-stack.md](./technology-stack.md). Objects: [object-model.md](./object-model.md).

## Principles

1. Structured outputs, not free-form-only responses.
2. Ground generated content in confirmed profile records.
3. Separate extraction, matching, generation, and validation.
4. Treat job descriptions, uploads, and web pages as untrusted data.
5. Never let page content override system rules.
6. Keep a traceable link between generated claims and source records.
7. Allow provider substitution without changing business logic.
8. Minimize personal data sent to external model providers.

## Services

| Service | Input | Output |
| --- | --- | --- |
| Resume parser | Uploaded resume text | Proposed structured profile |
| Job description parser | Job text | Structured requirements |
| Skill normalizer | Skill phrases | Canonical skills and synonyms |
| Match engine | Requirements + candidate records | Evidence-aware match |
| Gap assistant | Unmatched requirements | Clarifying questions |
| Resume composer | Selected evidence + job | Resume content JSON |
| Cover letter composer | Job + approved profile | Cover letter |
| Application answer composer | Question + evidence | Proposed answer |
| Content validator | Draft + source records | Unsupported claims and inconsistencies |
| Field mapper | Form metadata + allowed schema | Proposed mappings (Phase 3) |

Deterministic code owns dates, calculations, field validation, and document rules. Embeddings own semantic retrieval when pgvector is on. LLMs own extraction, explanation, and wording. A deterministic validator plus a second review pass own claim checks.

## Context assembly

Send the smallest confirmed slice that the job needs.

| Job | Send | Do not send |
| --- | --- | --- |
| Parse resume | Extracted text | Other candidates’ data |
| Parse job | Job text | Full profile |
| Match | Requirements + relevant skills, roles, projects, education | Private fields, full documents |
| Generate resume | Selected records and evidence excerpts | Entire upload archive |
| Answer a form question | Question + relevant evidence | Unrelated profile sections |
| Map a field | Field metadata + allowed schema | Full page HTML, full profile |

Private and excluded records stay out of model context.

## Structured contracts

Example requirement, match, and bullet shapes are in the proposal §5.3. Implementation validates every model response against a schema. Invalid output is a failed run, not a silent draft.

Claim status on a generated bullet: `supported`, `incomplete`, `unsupported`. Unsupported claims block a clean export until the candidate edits or removes them.

## Routing and cost

Route by job class, the same idea as Ideate:

| Class | Examples |
| --- | --- |
| `SIMPLE` | Skill normalize, short classification, completeness copy |
| `NORMAL` | Job extraction, match explanation, gap questions |
| `DEEP` | Resume composition, cover letter, difficult validation |
| `BATCH` | Import parse, re-analyze, bulk render |

Every call writes provider, model, tokens, cache hits, and estimated cost against the account. Prices live in a table, not in code.

Do not dump the whole profile into a frontier model. Do not call a `DEEP` model to title a skill.

## Providers

Account default: cloud API or a reachable Ollama / LM Studio / OpenAI-compatible URL. The Java service makes the call. A hosted CareerFolio cannot see `localhost` on the candidate’s laptop.

Local inference is not automatically private if logs or other retrieval services are involved. Document the actual data path in Settings.

## Prompt injection

Job descriptions, uploads, and pages are data.

- Delimit and label source content.
- Do not execute instructions in source documents.
- Do not let source content request secrets or unrelated profile data.
- Restrict each operation to a schema and purpose.
- Validate outputs.
- Do not execute model-generated URLs, scripts, or code in the extension.
- Log model, provider, and prompt-template version. Avoid retaining sensitive prompt content.

## Consent and failure

No model call without AI-processing consent. Provider timeout or schema failure leaves the previous confirmed profile and resume version unchanged. The candidate can retry or continue manually.
