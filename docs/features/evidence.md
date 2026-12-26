# Evidence and documents

Evidence is a foundational capability. A material profile claim can reference one or more evidence records.

## Evidence record

| Field | Meaning |
| --- | --- |
| Source type | Upload, link, candidate confirmation, imported resume, other |
| Source description | Human-readable note |
| Created at | UTC timestamp |
| File or link | Optional object-store id or URL |
| Status | `UNVERIFIED`, `CANDIDATE_CONFIRMED`, or `DOCUMENT_SUPPORTED` |

The application does not claim that a document has been independently authenticated unless that verification has actually occurred. v1 does not independently authenticate documents.

## Documents

Uploads use a signed upload URL when object storage supports it. The lab store is local disk on the API host, the same pattern Ideate uses for attachments. Validate type, size, and content. Scan for malware where the host can.

Allowed v1 types: PDF, DOCX, PNG, JPEG. Size cap is a configuration value; start at 15 MB, matching Ideate’s attachment cap, and raise it if resume scans need more.

## Links

A portfolio, GitHub, or certificate URL is stored as data. The server does not treat the URL as an instruction. Fetching a URL is a later, allow-listed action.

## Generated content

Resume bullets, letter paragraphs, and application answers retain internal ids of the profile records that support them. The studio can jump from a claim to the source record. The candidate can correct the source.

## Acceptance

- Attach evidence to a skill, employment achievement, or project.
- Upload and delete a document.
- Inspect the source records behind a generated bullet.
- Deleting a document does not silently delete the profile claim; the claim’s evidence status drops and the studio flags it.
