# Settings and privacy

Settings lives on the Ideate shell: account, appearance, AI, privacy, export, deletion. Phase 3 adds connected extensions.

## Sections

| Section | Contents |
| --- | --- |
| Account | Display name, verified email, persona, sign out |
| Appearance | Color mode, theme family, accent, type, frosted glass — same controls as Ideate Profile |
| AI | Provider default, local base URL when the deployment can reach it, consent to send profile excerpts to a model |
| Privacy | What leaves the server, retention notes, consent history |
| Data | Export, delete uploaded documents, delete account |
| Extensions | Phase 3: paired installations and revoke |

## Consent

The first model call waits for AI-processing consent. The consent screen names the configured provider class (cloud API or local/Ollama endpoint) without dumping secrets. Changing provider later asks again if the data path changes.

## Appearance

CareerFolio copies Ideate’s appearance document. Server preferences win after sign-in so a second account on the same machine does not inherit the previous chrome. See [workspace-ui.md](../workspace-ui.md).

## Acceptance

- Change persona without rewriting profile records.
- Withdraw AI consent; subsequent generation is refused until consent returns.
- Export includes profile, evidence metadata, jobs, resume versions, and applications.
- Delete removes account-owned rows and stored files.
