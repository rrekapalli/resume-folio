# Browser extension (feature)

Platform and security detail: [browser-extension.md](../browser-extension.md). This file is the candidate-facing behaviour.

Phase 3. Chrome and Edge. Manifest V3. Shared Chromium codebase.

## Workflow

1. Candidate opens a job application page.
2. Extension activates only on a permitted user action or an explicitly enabled supported-site workflow.
3. Extension identifies visible form fields.
4. It extracts labels, names, ids, placeholders, types, required status, and surrounding descriptions.
5. Candidate reviews detected fields in the side panel.
6. Extension requests only the profile fields required for the current task.
7. Field mapper proposes a mapping.
8. Candidate reviews mappings and values.
9. Candidate chooses fill selected or fill all approved fields.
10. Extension fills supported fields and reports skipped fields.
11. Candidate reviews the website form and submits manually.

## Side panel

- Detected employer and job title, if available
- Detected fields and proposed mappings
- Candidate values
- Confidence or ambiguity
- Checkboxes
- Fill selected fields
- AI answer suggestions
- Resume selection and upload assistance
- Unsupported field report

## Rules

- No automatic submission
- No hidden-field manipulation
- No filling before approval
- Sensitive fields require explicit review
- Candidate can clear or correct values
- Candidate can stop the operation
- Show filled, skipped, and failed fields

## Acceptance

- Connect and disconnect the extension.
- Least-privilege permissions.
- Inspect mappings before fill.
- Fill supported fields without submitting.
- Report unsupported fields.
- AI answers require approval.
- Revoking the extension invalidates its credentials.
