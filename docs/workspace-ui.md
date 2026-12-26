# Workspace UI

The shell is Ideate’s, as built under `ui/apps/ideate`. CareerFolio copies `ideate-app-shell` and `workspace-shell` and fills them. It does not mount the idea graph, ngDiagram canvas, talk tree, or object cards.

Visual chrome follows Ideate, which follows the MoneyTree workstation: `--mt-*` tokens, appearance (color mode, family, accent, type, frosted glass), 3rem header and footer, 48px icon rails, and side drawers. CareerFolio keeps that density. It does not copy Ideate’s thinking IDE metaphors or MoneyTree’s trading screens.

Reference implementation: `D:\Code\Personal\Ideate\ui\apps\ideate\src\app\core\shell` and `workspace-shell.component.html`. Ideate region list: `D:\Code\Personal\Ideate\Docs\workspace-ui.md`.

## Form factors

| Surface | Role |
| --- | --- |
| Desktop / laptop browser | Primary. Full shell. |
| Tablet | Same app; collapse a drawer so the editor still fits. |
| Phone | Not v1 authoring. Resume editing and profile density belong on a wide window. |

PWA means installable shell. Profile, jobs, and AI still require the Java API.

## Account home

Home is **continue or start**, not a marketing dashboard.

- Continue: profile completeness, recent jobs, recent resumes, application pipeline, pending gap questions, follow-up reminders.
- Start: add a job, open the profile, or open resume studio.

After sign-in and onboarding, home is this continue screen. There is no sample profile and no seeded jobs.

## Shell

```text
┌─ App title bar (fixed)  CareerFolio · destination · persona     🔍 Search (top right) ─┐
│ LEFT RAIL │ LEFT DRAWER          │ CENTER                        │ RIGHT DRAWER        │
│ 48px      │ Profile sections /   │ Editor tabs                   │ Evidence, match,    │
│ Home      │ Jobs / Resumes /     │ Profile · Job · Resume ·      │ claim warnings,     │
│ Profile   │ Applications         │ Application · Preview         │ AI draft            │
│ Jobs      │                      │                               │                     │
│ Resumes   │                      ├─ Bottom panel (collapsible) ──┤                     │
│ Apps      │                      │ Validation | Export jobs      │                     │
│ Settings  │                      │                               │                     │
└───────────┴──────────────────────┴───────────────────────────────┴─────────────────────┘
```

Left and right are collapsible drawers. Each drawer has a fixed header, a scrolling body, and a fixed footer. Collapse leaves the 48px rail. Drawers do not cover the title bar or the footer.

| IDE region | CareerFolio |
| --- | --- |
| Activity bar | Left rail: Home, Profile, Jobs, Resumes, Applications. Settings at the foot. |
| Explorer | Left drawer: the current destination’s tree (profile sections, job list, resume versions, applications). |
| Editor group | Center: the open record, resume studio, or preview. |
| Panel | Bottom: validation warnings, export job status. Collapsed until opened. |
| Secondary sidebar | Right drawer: evidence, match detail, claim sources, AI draft review. Collapsed until a selection needs it. |
| Title bar search | Global search: profile records, jobs, resumes, applications. |

The proposal’s top-level destinations map onto this rail:

| Proposal nav | CareerFolio rail |
| --- | --- |
| Dashboard | Home |
| My Profile | Profile |
| Job Opportunities | Jobs |
| Resume Studio | Resumes |
| Applications | Applications |
| Templates | Inside resume studio, not a rail item |
| Settings | Rail foot, and account Profile for appearance |

## Destinations

### Home

Completeness, recent jobs, recent resumes, pipeline, pending questions, follow-ups. Empty profile: complete the profile. Empty jobs: paste a description.

### Profile

Left drawer lists sections. Center is the section editor (reactive forms, typed models). Right drawer shows evidence for the selected record, provenance state, and privacy flags. Unsaved-change state is visible. Autosave only where it cannot confirm an imported row by accident.

### Jobs

Left drawer lists opportunities. Center is intake (paste first), extracted fields, and the requirement list. Right drawer is match, evidence, and gap questions. Generate resume is a primary action on a reviewed job.

### Resumes

Left drawer: repos, then branches, then commit history. Center: working tree editor for HEAD, or a read-only historical commit. History explorer and compare are center tabs. Actions: Commit, New branch from this commit, Compare, Restore as new commit, Merge branch. Right drawer is claim sources and validation warnings.

### Applications

Left drawer is the list (Kanban later). Center is the application record, documents used, answers, interviews, notes. Status changes are explicit.

### Settings

Same tile pattern as Ideate settings: identity, appearance shortcut, AI, privacy, export, deletion. Phase 3 adds extensions.

## Appearance

Account Profile is the canonical appearance surface, as in Ideate. Tokens stay `--mt-*` plus CareerFolio aliases where a product color is needed. Appearance caches in `localStorage` and hydrates from server preferences after login.

New surfaces use empty, loading, and error states, 48px icon hits, primary focus rings, and 120–180ms motion that honors `prefers-reduced-motion`.

## Evidence and AI chrome

Verified profile facts and AI suggestions use distinct chips. A generated bullet that needs review is marked. Warnings are readable, not alarmist. Source jump opens the profile record.

## Empty states

| Place | Copy |
| --- | --- |
| No profile sections filled | Add your contact details and education to start. |
| No jobs | Paste a job description. |
| No resumes | Compose a resume from your profile. |
| No applications | Track a job after you export or apply. |
| Search miss | Nothing matches that search. |
| AI consent off | Turn on AI processing in Settings to analyze or generate. |

## What this shell is not

- Not Ideate Chat as the landing tab
- Not a graph canvas
- Not a phone-first resume builder
- Not a separate Templates app
