# Architecture

Provisional shape only. No implementation at inception.

CareerFolio is a sibling of Ideate: Angular 22 PWA, Java 25 API, Postgres on `pg18`, Proxmox LXCs, Google and personal Microsoft sign-in. It is a modular monolith. Kafka, a search cluster, and extra microservices wait for a demonstrated need.

## System sketch

```text
                 ┌──────────────────────────────┐
                 │     CareerFolio UI           │
                 │ Angular 22 PWA + @ideate/ui  │
                 │ Ideate shell, CareerFolio    │
                 │ destinations                 │
                 └──────────────┬───────────────┘
                                │ HTTPS / REST  /v1
                                v
                 ┌──────────────────────────────┐
                 │     Java 25 API              │
                 │ Identity • Profile • Evidence│
                 │ Jobs • Match • Resume        │
                 │ Applications • Extension     │
                 │ AI orchestration • Render    │
                 │ Audit • Jobs                 │
                 └──────┬───────────┬───────────┘
                        │           │
           PostgreSQL 18│           │ local disk (lab)
           careerfolio  │           │ object store later
                        │           │
                        │     AI provider adapter
                        │      ├── Ollama
                        │      ├── Cloud LLM API
                        │      └── Other compatible
                        v
              Chrome / Edge extension (Phase 3)
              short-lived extension token → /v1/extension
```

## Modules

One Spring Boot deployable, organized as:

- identity
- candidate-profile
- evidence
- job-opportunity
- job-analysis
- matching
- resume
- templates
- application
- extension
- ai-orchestration
- document-rendering
- audit
- notification
- usage

Extract a service only when scaling, deployment, ownership, or fault isolation justifies it.

## UI principles

- Facts live on the profile. Presentation lives on resume versions.
- AI suggestions are visually distinct from confirmed facts.
- The right drawer shows sources and warnings for the current selection.
- Manual edit is always available.
- Unsupported extension fields are listed, not guessed into a fill.

## Request path

1. nginx on the app LXC serves the PWA and proxies `/v1`, `/oauth2`, and `/login/oauth2` to the API.
2. The API checks the CareerFolio session cookie.
3. Domain modules read and write Postgres.
4. AI jobs assemble a minimal context, call a provider adapter, validate structured output, and write a run row.
5. Rendering reads resume JSON + template and writes PDF/DOCX to the object store.

The browser never calls a model. API keys and Ollama base URLs stay on the server.

## Background jobs

Asynchronous work: resume import, large job analysis, resume generation, PDF/DOCX render, malware scan, notifications. Jobs are idempotent where possible. The UI polls or receives status. A modular monolith can run a worker thread pool before a separate worker process exists.

## Storage

| Concern | Choice |
| --- | --- |
| Accounts, profile, jobs, versions | PostgreSQL 18, database `careerfolio` |
| Semantic retrieval | pgvector, optional, after the embedding model is chosen |
| Uploads and generated files | Local disk on the API LXC in the lab (`CAREERFOLIO_STORAGE_ROOT`); S3-compatible later |
| Sessions | JWT cookies, same pattern as Ideate |

## Security baseline

TLS on the public URL. Per-account authorization. Audit of profile, export, extension, and account actions. Rate limits on AI and extension endpoints. Upload validation. Secrets in `.env`, not in images. See [privacy.md](./privacy.md) and [authentication.md](./authentication.md).

## Why this shape

Ideate already runs this client, this API generation, this database host, and this deploy path. CareerFolio copies that foundation and replaces the idea graph with a career profile. The proposal’s Angular 20+ / Java 21+ / email-password defaults are superseded by the Ideate platform the rest of this product family uses.
