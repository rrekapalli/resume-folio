# CareerFolio docs

Inception notes for an Angular SaaS that keeps one structured career profile and produces truthful, job-specific resumes, letters, and application help from it.

The original write-up is [proposals/CareerFolio_Detailed_Project_Specification.md](./proposals/CareerFolio_Detailed_Project_Specification.md). The documents below are the specification to build. Where the proposal and these notes differ, these notes win: CareerFolio is a sibling of [Ideate](https://github.com/rrekapalli/Ideate) and uses that app’s shell, styling, infrastructure, deployment, and sign-in.

Read these in order if you are new to the project:

1. [Vision](./vision.md) — what the product actually is
2. [Product brief](./product-brief.md) — users, lifecycle, naming, and what ships first
3. [Personas](./personas.md) — graduate, experienced professional, and executive lenses
4. [Use cases](./use-cases/README.md) — walks through the same product for each persona
5. [Features](./features.md) — catalog, with phase and priority
6. [Workspace UI](./workspace-ui.md) — Ideate shell, CareerFolio destinations
7. [Object model](./object-model.md) — profile facts, evidence, jobs, resumes, applications
8. [Data model](./data-model.md) — tables on Postgres
9. [Technology stack](./technology-stack.md) — Angular 22 PWA + Java 25, copied from Ideate
10. [Architecture](./architecture.md) — modular monolith, no implementation yet
11. [Java backend AI](./java-backend-ai.md) — grounded generation, routing, usage ledger
12. [API](./api.md) — `/v1` REST surface
13. [Authentication](./authentication.md) — Google and personal Microsoft, same flow as Ideate
14. [Privacy](./privacy.md) — what is stored, what a model may see, candidate rights
15. [Browser extension](./browser-extension.md) — Chrome and Edge Manifest V3, Phase 3
16. [Proxmox deployment](./deployment-proxmox.md) — LXC shape, Postgres, Tailscale
17. [Roadmap](./roadmap.md) — build order and definition of done
18. [Open questions](./open-questions.md) — what still needs a decision
19. [Proposal](./proposals/CareerFolio_Detailed_Project_Specification.md) — the 25 December 2026 baseline

These files are the working memory of the product, not marketing copy. Prefer revising them over adding application code until the object model and the first profile shell feel stable. The proposal stays a draft source. Working briefs in this folder are the build contract.

Doc shape reference: [Ideate Docs](https://github.com/rrekapalli/Ideate/tree/main/Docs). Shell and runtime reference: Ideate as built (`ui/apps/ideate`, Java 25 API, Proxmox LXCs 7201/7202/7203).
