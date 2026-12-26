# Open questions

Refinement list. Closed items are decisions already taken so the first build can start. Open items should not block Milestone 0.

## Closed for inception

- Product name in UI and docs: **CareerFolio**. Repo: `resume-folio`. Closed unless a naming pass replaces it.
- Platform: Ideate’s Angular 22 PWA, Java 25, `@ideate/ui` chrome, Postgres on `pg18`, Proxmox LXCs, Google and personal Microsoft sign-in. Closed. The proposal’s Angular 20+ / Java 21+ / email-password baseline is superseded.
- API prefix: `/v1`. Closed.
- One master profile per account in v1. Resume versions carry role-family emphasis. Closed for v1.
- Persona required at onboarding; graduate, experienced, executive. Closed.
- First job intake path: paste. URL and file follow. Closed.
- First public web release: profile, resume studio, job match, grounded generation, tracker. Extension follows. Closed.
- Autofill never submits. Closed.
- Match shows a fit band. A numeric hiring probability is out. Closed.
- Lab object store: local disk on the API LXC. Closed for the lab.
- Proposed VMIDs 7501/7502/7503. Confirm they are free before clone. Closed as a proposal.
- Adult-only initial service. Closed unless a later compliance design changes it.
- English first. Closed for v1.

## Product

- Is CareerFolio the ship name, or should the UI say Resume Folio to match the repo?
- Launch geography: India first, global, or both? Privacy review depends on this.
- Should v1.1 allow a second master profile (technical vs management), or do resume versions remain enough?
- Which job portals receive the first extension adapters?
- Paid plans: defer checkout, but should usage credits exist before public launch?
- Retention period for uploaded source resumes and generated documents?
- Interview preparation: Phase 4, as the proposal recommends?

## Resume and documents

- PDF renderer choice at scaffold: HTML-to-PDF versus a dedicated library. Acceptance is selectable text and stable reading order.
- Resume import in Milestone A or C? Catalog marks it P1 in Phase 1.
- Maximum upload size: start at 15 MB?

## AI

- Default lab provider: Ollama on the tailnet, or a cloud key in `.env`?
- When does pgvector turn on — skill synonymy in Milestone C, or later?
- Exact credit weights, if credits ship before paid plans.

## Extension

- First supported hosts for adapters.
- Chrome Web Store and Edge Add-ons listing timing relative to the web launch.

## Deployment

- Confirm 7501–7503 are unused on the Proxmox host.
- Marketing website in the first deploy, or after the app walk works?
- Postgres port: follow Ideate `6432` or BizMod `5432`? This note currently follows Ideate.

## Next refinement sessions

1. Confirm product name and VMIDs.
2. Scaffold Milestone 0 from Ideate.
3. Freeze profile field lists against [object-model.md](./object-model.md).
4. Choose the PDF renderer with a one-page ATS export test.
