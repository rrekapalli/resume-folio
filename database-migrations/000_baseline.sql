-- CareerFolio baseline. PostgreSQL 18. No AGE. No pgvector.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS schema_migrations (
    filename TEXT PRIMARY KEY,
    applied_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS account (
    id TEXT PRIMARY KEY,
    email TEXT NOT NULL UNIQUE,
    display_name TEXT NOT NULL,
    picture_url TEXT,
    last_login_at TIMESTAMPTZ,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    persona TEXT CHECK (persona IS NULL OR persona IN ('graduate', 'experienced', 'executive')),
    onboarding_complete BOOLEAN NOT NULL DEFAULT FALSE,
    consent_ai BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS account_identity (
    provider TEXT NOT NULL CHECK (provider IN ('GOOGLE', 'MICROSOFT')),
    provider_subject TEXT NOT NULL,
    account_id TEXT NOT NULL REFERENCES account(id),
    email TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (provider, provider_subject)
);

CREATE INDEX IF NOT EXISTS account_identity_account_id_idx ON account_identity (account_id);
CREATE INDEX IF NOT EXISTS account_identity_email_idx ON account_identity (email);

CREATE TABLE IF NOT EXISTS auth_refresh_token (
    jti TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    token_hash TEXT NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS auth_refresh_token_account_id_idx ON auth_refresh_token (account_id);

CREATE TABLE IF NOT EXISTS auth_login_code (
    code TEXT PRIMARY KEY,
    access_token TEXT NOT NULL,
    refresh_token TEXT NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS preferences (
    account_id TEXT PRIMARY KEY REFERENCES account(id),
    preferences_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS candidate_profile (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL UNIQUE REFERENCES account(id),
    full_name TEXT NOT NULL DEFAULT '',
    headline TEXT NOT NULL DEFAULT '',
    location TEXT NOT NULL DEFAULT '',
    phone TEXT NOT NULL DEFAULT '',
    email TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS account_ai_settings (
    account_id TEXT PRIMARY KEY REFERENCES account(id),
    provider TEXT NOT NULL DEFAULT 'ollama',
    model TEXT NOT NULL DEFAULT 'llama3.1:8b',
    consent_ai BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS candidate_link (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    label TEXT NOT NULL DEFAULT '',
    url TEXT NOT NULL,
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS professional_summary (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    title TEXT NOT NULL DEFAULT '',
    body TEXT NOT NULL DEFAULT '',
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS education (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    institution TEXT NOT NULL DEFAULT '',
    qualification TEXT NOT NULL DEFAULT '',
    field TEXT NOT NULL DEFAULT '',
    start_date DATE,
    end_date DATE,
    details TEXT NOT NULL DEFAULT '',
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS employment (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    employer TEXT NOT NULL DEFAULT '',
    title TEXT NOT NULL DEFAULT '',
    employment_type TEXT NOT NULL DEFAULT '',
    location TEXT NOT NULL DEFAULT '',
    work_arrangement TEXT NOT NULL DEFAULT '',
    start_date DATE,
    end_date DATE,
    current_flag BOOLEAN NOT NULL DEFAULT FALSE,
    department TEXT NOT NULL DEFAULT '',
    leadership_scope TEXT NOT NULL DEFAULT '',
    team_size INTEGER,
    reason_for_leaving TEXT NOT NULL DEFAULT '',
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS employment_responsibility (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    employment_id TEXT NOT NULL REFERENCES employment(id) ON DELETE CASCADE,
    body TEXT NOT NULL DEFAULT '',
    sort_order INTEGER NOT NULL DEFAULT 0,
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS employment_achievement (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    employment_id TEXT NOT NULL REFERENCES employment(id) ON DELETE CASCADE,
    body TEXT NOT NULL DEFAULT '',
    metric TEXT NOT NULL DEFAULT '',
    sort_order INTEGER NOT NULL DEFAULT 0,
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS skill (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    name TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'technical',
    proficiency TEXT NOT NULL DEFAULT '',
    years_used NUMERIC,
    last_used DATE,
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS project (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    name TEXT NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    organization TEXT NOT NULL DEFAULT '',
    role TEXT NOT NULL DEFAULT '',
    start_date DATE,
    end_date DATE,
    problem TEXT NOT NULL DEFAULT '',
    actions TEXT NOT NULL DEFAULT '',
    outcomes TEXT NOT NULL DEFAULT '',
    confidential BOOLEAN NOT NULL DEFAULT FALSE,
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS certification (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    name TEXT NOT NULL DEFAULT '',
    issuer TEXT NOT NULL DEFAULT '',
    issued_on DATE,
    expires_on DATE,
    credential_id TEXT NOT NULL DEFAULT '',
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS publication (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    title TEXT NOT NULL DEFAULT '',
    venue TEXT NOT NULL DEFAULT '',
    published_on DATE,
    url TEXT NOT NULL DEFAULT '',
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS language_proficiency (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    language TEXT NOT NULL DEFAULT '',
    proficiency TEXT NOT NULL DEFAULT '',
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS achievement (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    title TEXT NOT NULL DEFAULT '',
    body TEXT NOT NULL DEFAULT '',
    awarded_on DATE,
    provenance TEXT NOT NULL DEFAULT 'CANDIDATE_ENTERED',
    private_flag BOOLEAN NOT NULL DEFAULT FALSE,
    excluded_from_docs BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS candidate_document (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    filename TEXT NOT NULL,
    content_type TEXT NOT NULL,
    byte_size BIGINT NOT NULL,
    storage_path TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS evidence_record (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    title TEXT NOT NULL DEFAULT '',
    kind TEXT NOT NULL DEFAULT 'note',
    document_id TEXT REFERENCES candidate_document(id) ON DELETE SET NULL,
    notes TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS evidence_link (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    evidence_id TEXT NOT NULL REFERENCES evidence_record(id) ON DELETE CASCADE,
    record_type TEXT NOT NULL,
    record_id TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS job_opportunity (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    title TEXT NOT NULL DEFAULT '',
    company TEXT NOT NULL DEFAULT '',
    location TEXT NOT NULL DEFAULT '',
    source_url TEXT NOT NULL DEFAULT '',
    source_kind TEXT NOT NULL DEFAULT 'paste',
    raw_text TEXT NOT NULL DEFAULT '',
    status TEXT NOT NULL DEFAULT 'captured',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS job_requirement (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    job_opportunity_id TEXT NOT NULL REFERENCES job_opportunity(id) ON DELETE CASCADE,
    requirement_type TEXT NOT NULL DEFAULT 'skill',
    text TEXT NOT NULL,
    source_span TEXT NOT NULL DEFAULT '',
    candidate_corrected BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS job_match (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    job_opportunity_id TEXT NOT NULL REFERENCES job_opportunity(id) ON DELETE CASCADE,
    fit_band TEXT NOT NULL DEFAULT 'unknown',
    summary TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS job_match_detail (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    job_match_id TEXT NOT NULL REFERENCES job_match(id) ON DELETE CASCADE,
    requirement_id TEXT NOT NULL REFERENCES job_requirement(id) ON DELETE CASCADE,
    evidence_text TEXT NOT NULL DEFAULT '',
    source_record_ids JSONB NOT NULL DEFAULT '[]'::jsonb,
    status TEXT NOT NULL DEFAULT 'gap'
);

CREATE TABLE IF NOT EXISTS gap_question (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    job_opportunity_id TEXT NOT NULL REFERENCES job_opportunity(id) ON DELETE CASCADE,
    question TEXT NOT NULL,
    answer TEXT NOT NULL DEFAULT '',
    approved_to_profile BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS resume_template (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    kind TEXT NOT NULL,
    ats_first BOOLEAN NOT NULL DEFAULT FALSE,
    version INTEGER NOT NULL DEFAULT 1
);

INSERT INTO resume_template (id, name, kind, ats_first, version) VALUES
    ('tpl_ats', 'ATS-friendly', 'ats', TRUE, 1),
    ('tpl_modern', 'Modern professional', 'modern', FALSE, 1),
    ('tpl_executive', 'Executive', 'executive', FALSE, 1),
    ('tpl_technical', 'Technical / engineering', 'technical', FALSE, 1),
    ('tpl_graduate', 'Graduate', 'graduate', FALSE, 1)
ON CONFLICT (id) DO NOTHING;

CREATE TABLE IF NOT EXISTS resume_repo (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    name TEXT NOT NULL,
    job_opportunity_id TEXT REFERENCES job_opportunity(id) ON DELETE SET NULL,
    default_branch TEXT NOT NULL DEFAULT 'main',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS resume_commit (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    repo_id TEXT NOT NULL REFERENCES resume_repo(id) ON DELETE CASCADE,
    branch_name TEXT NOT NULL,
    parent_commit_id TEXT REFERENCES resume_commit(id),
    message TEXT NOT NULL,
    content_json JSONB NOT NULL,
    template_id TEXT NOT NULL REFERENCES resume_template(id),
    resume_type TEXT NOT NULL DEFAULT 'chronological',
    length_mode TEXT NOT NULL DEFAULT 'one-page',
    source_record_ids JSONB NOT NULL DEFAULT '[]'::jsonb,
    generation_meta JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS resume_branch (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    repo_id TEXT NOT NULL REFERENCES resume_repo(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    tip_commit_id TEXT REFERENCES resume_commit(id),
    created_from_commit_id TEXT REFERENCES resume_commit(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (repo_id, name)
);

CREATE TABLE IF NOT EXISTS resume_draft (
    repo_id TEXT PRIMARY KEY REFERENCES resume_repo(id) ON DELETE CASCADE,
    account_id TEXT NOT NULL REFERENCES account(id),
    branch_name TEXT NOT NULL DEFAULT 'main',
    content_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    template_id TEXT NOT NULL DEFAULT 'tpl_ats',
    resume_type TEXT NOT NULL DEFAULT 'chronological',
    length_mode TEXT NOT NULL DEFAULT 'one-page',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE OR REPLACE VIEW resume_version AS
SELECT id, account_id, repo_id, branch_name, parent_commit_id, message, content_json,
       template_id, resume_type, length_mode, source_record_ids, generation_meta, created_at
FROM resume_commit;

CREATE TABLE IF NOT EXISTS cover_letter_version (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    job_opportunity_id TEXT REFERENCES job_opportunity(id) ON DELETE SET NULL,
    resume_commit_id TEXT REFERENCES resume_commit(id),
    version_no INTEGER NOT NULL DEFAULT 1,
    body TEXT NOT NULL DEFAULT '',
    word_limit INTEGER,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS application (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    job_opportunity_id TEXT REFERENCES job_opportunity(id) ON DELETE SET NULL,
    resume_commit_id TEXT REFERENCES resume_commit(id),
    letter_version_id TEXT REFERENCES cover_letter_version(id),
    status TEXT NOT NULL DEFAULT 'SAVED',
    notes TEXT NOT NULL DEFAULT '',
    follow_up_on DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS application_answer (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    application_id TEXT NOT NULL REFERENCES application(id) ON DELETE CASCADE,
    question TEXT NOT NULL,
    answer TEXT NOT NULL DEFAULT '',
    word_limit INTEGER,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS application_activity (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    application_id TEXT NOT NULL REFERENCES application(id) ON DELETE CASCADE,
    kind TEXT NOT NULL,
    body TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS extension_installation (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    label TEXT NOT NULL DEFAULT 'Chrome',
    token_hash TEXT NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS extension_pairing (
    code TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS audit_event (
    id TEXT PRIMARY KEY,
    account_id TEXT REFERENCES account(id),
    kind TEXT NOT NULL,
    detail TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS ai_generation_run (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    kind TEXT NOT NULL,
    provider TEXT NOT NULL,
    model TEXT NOT NULL,
    prompt_version TEXT NOT NULL DEFAULT 'v1',
    input_tokens INTEGER NOT NULL DEFAULT 0,
    output_tokens INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS usage_event (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    kind TEXT NOT NULL,
    tokens INTEGER NOT NULL DEFAULT 0,
    estimated_cost_minor INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS background_job (
    id TEXT PRIMARY KEY,
    account_id TEXT NOT NULL REFERENCES account(id),
    kind TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'queued',
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    result JSONB NOT NULL DEFAULT '{}'::jsonb,
    error TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS candidate_profile_account_idx ON candidate_profile (account_id);
CREATE INDEX IF NOT EXISTS employment_account_dates_idx ON employment (account_id, start_date, end_date);
CREATE INDEX IF NOT EXISTS skill_account_idx ON skill (account_id);
CREATE INDEX IF NOT EXISTS job_opportunity_account_created_idx ON job_opportunity (account_id, created_at);
CREATE INDEX IF NOT EXISTS job_requirement_job_type_idx ON job_requirement (job_opportunity_id, requirement_type);
CREATE INDEX IF NOT EXISTS job_match_account_job_idx ON job_match (account_id, job_opportunity_id);
CREATE INDEX IF NOT EXISTS resume_commit_repo_created_idx ON resume_commit (repo_id, created_at);
CREATE INDEX IF NOT EXISTS application_account_status_idx ON application (account_id, status, updated_at);
CREATE INDEX IF NOT EXISTS evidence_record_account_created_idx ON evidence_record (account_id, created_at);
