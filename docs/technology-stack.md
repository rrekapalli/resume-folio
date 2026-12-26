# Technology stack

CareerFolio copies the runtime Ideate already runs. It is a separate application. It does not extend Ideate’s object graph.

The proposal’s “Angular 20+ / Java 21+ / email registration” baseline is replaced by the Ideate platform named below.

## Client

| Choice | Why |
| --- | --- |
| **Angular 22 PWA** | Same generation as Ideate. Desktop/laptop first; tablet as a tighter layout. |
| TypeScript | Profile, job, and resume models are the product. |
| `@ideate/ui` | Shell primitives, copied from MoneyTree via Ideate. CareerFolio vendors or path-depends on that library; it does not invent a second chrome. |
| Reactive forms | Profile and job editors. |

**Not used:** ngDiagram, Ideate graph cards, Flutter, React.

Phone authoring is not v1.

## Backend

| Choice | Why |
| --- | --- |
| **Java 25** | Same as Ideate. Keys stay on the server. |
| **Spring Boot 4** | Same generation as Ideate. Modular monolith. |
| JDBC | Ideate’s persistence style. No second ORM experiment at inception. |
| Spring Security OIDC | Google and personal Microsoft. See [authentication.md](./authentication.md). |
| springdoc | OpenAPI for `/v1`. |
| Apache POI | DOCX render and resume import. Ideate already uses POI 5.4.0. |
| PDF | A maintained HTML-to-PDF or dedicated PDF renderer chosen at scaffold; selectable text is the acceptance test. |

## Data and files

| Choice | Why |
| --- | --- |
| PostgreSQL 18 at `pg18.tailce422e.ts.net` | Same host as Ideate. Database `careerfolio`. |
| PgBouncer port | Ideate uses `6432`. CareerFolio uses the same host and the port Ideate’s live `.env` uses, unless a later deploy note changes it. |
| pgvector | Optional. Add when skill similarity needs it. |
| Local disk | Lab object store for uploads and exports. |

Redis is optional and not required for the first scaffold.

## AI

| Choice | Why |
| --- | --- |
| Provider adapters | Cloud APIs and Ollama / OpenAI-compatible URL, same idea as Ideate. |
| Structured outputs | Extraction, match, generation, validation. |
| Usage ledger | Tokens and estimated cost per account. |

The browser never holds a model key. Consumer ChatGPT / Copilot subscriptions are not an API.

## Extension (Phase 3)

TypeScript, Manifest V3, Chromium APIs. Side panel. Background service worker for authenticated calls. No secrets in content scripts.

## Hosting

Lab: Proxmox LXCs cloned from MoneyTree templates 9001 and 9002. App host on Tailscale, Funnel for the public URL, same pattern as Ideate. See [deployment-proxmox.md](./deployment-proxmox.md).

## Observability

Actuator health, structured logs, OpenTelemetry when the first deploy is stable. Do not log full resumes, answers, or form values.

## What this stack is not

- Not email/password accounts
- Not a CareerFolio-specific identity provider
- Not Ideate’s AGE graph
- Not a fleet of microservices
- Not an implementation ticket. This file records intent.

## First scaffold (when authorized)

1. Angular 22 PWA workspace + Java 25 service shell, copied from Ideate’s layout (`ui/apps/careerfolio`, `backend/`).
2. Identity tables and Google / Microsoft sign-in against CareerFolio’s own client ids.
3. Empty profile shell in the Ideate chrome.
4. Profile CRUD for contact, education, employment, skills, projects.
5. Resume JSON, one ATS template, PDF/DOCX export.
6. Job paste, extraction, match, grounded generation.
7. Application tracker.
8. Proxmox deploy.
9. Extension after the web walk is accepted.
