# API

Versioned REST under `/v1`, the same prefix Ideate uses. The proposal’s `/api/v1` is superseded so nginx, cookies, and deploy scripts can follow Ideate.

JSON. OpenAPI. Correlation ids. Pagination on collections. Idempotency keys on retried writes. Rate limits on AI and extension routes. Authorization on every resource.

The SPA uses cookie sessions. The extension uses short-lived bearer tokens issued after pairing.

## Auth

```text
GET    /v1/auth/exchange?code=
POST   /v1/auth/refresh
POST   /v1/auth/logout
GET    /v1/me
GET    /v1/me/preferences
PUT    /v1/me/preferences
```

OIDC start and callback stay on `/oauth2/**` and `/login/oauth2/**`, proxied by nginx, as in Ideate.

## Profile

```text
GET    /v1/profile
PUT    /v1/profile
GET    /v1/profile/completeness

GET    /v1/profile/education
POST   /v1/profile/education
PUT    /v1/profile/education/{id}
DELETE /v1/profile/education/{id}

GET    /v1/profile/employment
POST   /v1/profile/employment
PUT    /v1/profile/employment/{id}
DELETE /v1/profile/employment/{id}

GET    /v1/profile/skills
POST   /v1/profile/skills
PUT    /v1/profile/skills/{id}
DELETE /v1/profile/skills/{id}

GET    /v1/profile/projects
POST   /v1/profile/projects
PUT    /v1/profile/projects/{id}
DELETE /v1/profile/projects/{id}

POST   /v1/profile/import
GET    /v1/profile/import/{jobId}
POST   /v1/profile/import/{jobId}/confirm
```

The same collection pattern covers certifications, publications, languages, summaries, and preferences.

## Evidence and documents

```text
POST   /v1/evidence
GET    /v1/evidence
GET    /v1/evidence/{id}
DELETE /v1/evidence/{id}

POST   /v1/documents/upload-url
POST   /v1/documents/complete-upload
GET    /v1/documents/{id}
DELETE /v1/documents/{id}
```

## Jobs and match

```text
POST   /v1/jobs
GET    /v1/jobs
GET    /v1/jobs/{id}
PUT    /v1/jobs/{id}
DELETE /v1/jobs/{id}

POST   /v1/jobs/{id}/analyze
GET    /v1/jobs/{id}/requirements
POST   /v1/jobs/{id}/match
GET    /v1/jobs/{id}/match
GET    /v1/jobs/{id}/gap-questions
POST   /v1/jobs/{id}/gap-answers
```

## Resumes and letters

```text
GET    /v1/resume-templates
POST   /v1/resumes
POST   /v1/jobs/{jobId}/resumes
GET    /v1/resumes
GET    /v1/resumes/{id}
PUT    /v1/resumes/{id}
GET    /v1/resumes/{id}/history
POST   /v1/resumes/{id}/commits
GET    /v1/resumes/{id}/commits/{commitId}
POST   /v1/resumes/{id}/branches
POST   /v1/resumes/{id}/compare
POST   /v1/resumes/{id}/restore
POST   /v1/resumes/{id}/merge
POST   /v1/resumes/{id}/validate
POST   /v1/resumes/{id}/render
GET    /v1/resumes/{id}/download?commitId=&format=

POST   /v1/jobs/{jobId}/letters
GET    /v1/letters/{id}
PUT    /v1/letters/{id}
```

`PUT /v1/resumes/{id}` saves the working tree. It does not create a version. Render and download require `commitId`.

## Applications

```text
POST   /v1/applications
GET    /v1/applications
GET    /v1/applications/{id}
PUT    /v1/applications/{id}
POST   /v1/applications/{id}/activities
POST   /v1/applications/{id}/answers/generate
PUT    /v1/applications/{id}/answers/{answerId}
```

## Extension (Phase 3)

```text
POST   /v1/extension/pairing/start
POST   /v1/extension/pairing/complete
GET    /v1/extension/profile-fields
POST   /v1/extension/field-mappings
POST   /v1/extension/answers/suggest
GET    /v1/extension/installations
DELETE /v1/extension/installations/{id}
```

`profile-fields` returns only the fields needed for the current approved task. There is no endpoint that downloads the entire profile to a page.

## Account data rights

```text
POST   /v1/account/export
POST   /v1/account/delete
GET    /v1/account/usage
```

## Errors

Standard error body: code, message, correlation id. 401 when the session is missing. 403 when the resource belongs to another account. 409 on version conflict.
