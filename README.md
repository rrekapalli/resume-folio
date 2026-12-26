# CareerFolio

AI-powered career profile, resume customization, and job application assistant.

CareerFolio keeps one structured professional profile and reuses it to pursue multiple jobs. Resumes, letters, and application answers are grounded views of that profile. The candidate reviews and submits applications.

The working specification lives in [`Docs/`](./Docs/). Start with [`Docs/README.md`](./Docs/README.md). The original proposal is [`Docs/proposals/CareerFolio_Detailed_Project_Specification.md`](./Docs/proposals/CareerFolio_Detailed_Project_Specification.md).

## Platform

CareerFolio is a sibling of [Ideate](https://github.com/rrekapalli/Ideate): same Angular 22 PWA shell and styling, same Java 25 API generation, same Postgres host, same Proxmox deploy path, same Google and personal Microsoft sign-in.

| Layer | Direction |
| --- | --- |
| Client | Angular 22 PWA |
| Design system | Ideate / MoneyTree workstation chrome (`@ideate/ui`) |
| Backend | Java 25 / Spring Boot 4 |
| Persistence | PostgreSQL 18 on `pg18`, database `careerfolio` |
| Sign-in | Google or personal Microsoft |

Application code is not scaffolded yet. Revise the docs until the object model and the first profile shell feel stable, then build Milestone 0 in [`Docs/roadmap.md`](./Docs/roadmap.md).

## Proposed lab URLs

- App: https://careerfolio.tailce422e.ts.net
- API: https://careerfolio.tailce422e.ts.net/v1/

See [`Docs/deployment-proxmox.md`](./Docs/deployment-proxmox.md) and [`Docs/authentication.md`](./Docs/authentication.md).
