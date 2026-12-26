# CareerFolio --- Product Requirements & Technical Specification

**Document type:** Product and Engineering Specification\
**Version:** 1.0\
**Status:** Proposed baseline\
**Date:** 25 December 2026\
**Product category:** AI-powered career profile, resume customization,
and job application assistant

------------------------------------------------------------------------

## 1. Executive Summary

CareerFolio is a web application and browser extension that helps a
candidate maintain one comprehensive, structured professional profile
and reuse it to pursue multiple job opportunities.

A candidate records their personal details, education, employment
history, skills, projects, certifications, achievements, publications,
preferences, and supporting evidence once. For each job opportunity,
CareerFolio analyzes the job description, matches requirements against
the candidate's verified profile, identifies gaps, recommends relevant
experience to emphasize, and generates a tailored resume and supporting
application content.

A companion Chrome/Edge extension can assist with application forms on
third-party career websites. It detects form fields, maps them to
candidate data, proposes answers to employer questions, and fills fields
after candidate approval. The candidate remains responsible for
reviewing and submitting applications.

CareerFolio is not merely a visual resume editor. Its core asset is a
structured, evidence-aware career profile that can produce multiple
truthful, job-specific representations.

### 1.1 Product objectives

1.  Maintain a complete, reusable, structured candidate profile.
2.  Generate job-specific resumes without changing the underlying career
    facts.
3.  Explain how well a candidate matches a job and why.
4.  Suggest improvements and ask clarifying questions when profile
    evidence is incomplete.
5.  Generate cover letters and answers to application questions grounded
    in candidate information.
6.  Assist with filling third-party job application forms through a
    browser extension.
7.  Track applications, generated documents, interviews, and outcomes.
8.  Preserve candidate control, privacy, and accuracy throughout the
    workflow.

### 1.2 Non-goals for the initial release

-   Automatically submitting applications without candidate approval.
-   Bypassing CAPTCHAs, MFA, bot detection, access controls, or website
    restrictions.
-   Scraping job portals at scale or circumventing their terms.
-   Guaranteeing interviews, job offers, ATS rankings, or recruiter
    responses.
-   Inventing qualifications, employers, dates, achievements, or
    experience.
-   Replacing a full applicant tracking system used by employers.
-   Providing legal, immigration, or professional licensing
    determinations.

------------------------------------------------------------------------

## 2. Product Scope and Release Strategy

### 2.1 Product components

  -----------------------------------------------------------------------
  Component                           Responsibility
  ----------------------------------- -----------------------------------
  CareerFolio Web                     Candidate onboarding, profile, job
                                      analysis, resume studio,
                                      application tracking, settings

  Browser Extension                   Detect supported application forms,
                                      map fields, show suggestions,
                                      autofill with approval

  Backend API                         Authentication, profile, job,
                                      resume, application, template, and
                                      extension APIs

  AI Orchestration                    Structured extraction, matching,
                                      recommendations, content
                                      generation, validation

  Document Renderer                   Produce consistent PDF and DOCX
                                      documents from structured content

  Data Store                          Persist profile, job, application,
                                      evidence, template, and audit data

  Object Storage                      Store uploaded source documents and
                                      generated artifacts
  -----------------------------------------------------------------------

### 2.2 Recommended release phases

**Phase 1 --- Career profile and resume foundation** - Account creation
and onboarding. - Structured master profile. - Profile completeness and
evidence tracking. - Resume templates and manual editing. - PDF and DOCX
export. - Version history.

**Phase 2 --- Job intelligence and AI customization** - Job description
input by paste, URL, or file. - Job requirement extraction. -
Candidate-to-job matching. - Gap analysis and clarification questions. -
Tailored resume generation. - Cover letter and application answer
generation. - Job/application tracker.

**Phase 3 --- Browser extension** - Chrome and Edge Manifest V3
extension. - Secure extension pairing and authentication. - Page and
form-field detection. - Semantic field mapping. - Candidate-approved
autofill. - AI-assisted answers for free-text questions. - Resume upload
assistance where technically supported.

**Phase 4 --- Expansion** - More job-site adapters. - Interview
preparation. - Career progression and skill-gap insights. - Additional
languages and regional formats. - Optional premium cloud AI providers. -
Team, university, placement-cell, or career-coach features, subject to
product validation.

------------------------------------------------------------------------

## 3. Personas and User Journeys

### 3.1 Primary personas

**Experienced professional** - Has multiple employers, projects, skills,
and achievements. - Needs different resume emphasis for different
roles. - Wants to avoid rewriting the same career history repeatedly.

**Graduate or early-career candidate** - Has education, internships,
academic projects, and certifications. - Needs help describing projects
and translating academic work into job-relevant evidence. - May have
limited employment history.

**Senior professional or executive** - Needs an executive profile,
leadership achievements, business impact, board/advisory work, and
selected career history. - May need longer CVs as well as concise
resumes.

### 3.2 Main user journey

1.  Register and verify account.
2.  Create a master profile manually or import an existing resume.
3.  Review extracted data and correct errors.
4.  Add missing experience, achievements, skills, and evidence.
5.  Add a job opportunity using a URL, pasted description, or uploaded
    file.
6.  Review extracted job requirements.
7.  View match analysis and missing-evidence questions.
8.  Generate a tailored resume and optional cover letter.
9.  Edit and approve the generated content.
10. Export documents or open the job website.
11. Use the extension to assist with application fields.
12. Review the completed application and submit it manually.
13. Track application status and outcomes.

### 3.3 UX principles

-   Candidate facts are stored once; job-specific presentation is
    generated separately.
-   AI suggestions must be distinguishable from verified profile facts.
-   Never silently overwrite the master profile when generating a
    resume.
-   Show the source of important claims wherever practical.
-   Candidate approval is required before autofill of sensitive or
    consequential fields.
-   Make manual editing possible at every important step.
-   Clearly communicate when a site or field is unsupported.

------------------------------------------------------------------------

## 4. Functional Requirements

Priority labels: - **P0:** Required for the first usable release. -
**P1:** Important follow-on capability. - **P2:** Later enhancement.

### 4.1 Identity, authentication, and account management

  -----------------------------------------------------------------------
  ID                      Requirement             Priority
  ----------------------- ----------------------- -----------------------
  AUTH-001                Support email-based     P0
                          registration and        
                          verification.           

  AUTH-002                Support secure login,   P0
                          logout, password reset, 
                          and session management. 

  AUTH-003                Support OAuth/OIDC      P1
                          identity providers as   
                          an optional extension.  

  AUTH-004                Support account export  P0
                          and deletion workflows. 

  AUTH-005                Support multi-factor    P1
                          authentication where    
                          available.              

  AUTH-006                Provide a page showing  P1
                          active sessions and     
                          connected browser       
                          extensions.             

  AUTH-007                Provide consent and     P0
                          privacy settings for AI 
                          processing and          
                          extension access.       
  -----------------------------------------------------------------------

### 4.2 Candidate master profile

The profile must be normalized and editable. It must not be a single
free-text resume blob.

  -----------------------------------------------------------------------
  ID                      Requirement             Priority
  ----------------------- ----------------------- -----------------------
  PROF-001                Store personal and      P0
                          contact information.    

  PROF-002                Store professional      P0
                          headline and summary.   

  PROF-003                Store education records P0
                          and academic details.   

  PROF-004                Store employment        P0
                          history, roles, dates,  
                          and responsibilities.   

  PROF-005                Store skills with       P0
                          category, proficiency,  
                          and evidence.           

  PROF-006                Store projects,         P0
                          contributions,          
                          technologies, and       
                          outcomes.               

  PROF-007                Store certifications,   P1
                          licenses, awards,       
                          publications, and       
                          languages.              

  PROF-008                Store career            P1
                          preferences, role       
                          preferences, locations, 
                          and work arrangements.  

  PROF-009                Allow multiple versions P1
                          of a professional       
                          summary and headline.   

  PROF-010                Track whether           P0
                          information is          
                          candidate-entered,      
                          imported, AI-suggested, 
                          or verified.            

  PROF-011                Allow profile sections  P0
                          and individual records  
                          to be marked private or 
                          excluded from generated 
                          documents.              

  PROF-012                Show profile            P1
                          completeness and        
                          missing information.    

  PROF-013                Support importing an    P1
                          existing resume and     
                          reviewing extracted     
                          information before      
                          saving.                 

  PROF-014                Support                 P2
                          candidate-defined       
                          custom questions and    
                          fields.                 
  -----------------------------------------------------------------------

#### 4.2.1 Employment record

Each employment record should support:

-   Employer name and optional normalized employer identifier.
-   Job title/designation.
-   Employment type.
-   Location and work arrangement.
-   Start and end dates.
-   Current-employment indicator.
-   Department or business unit.
-   Responsibilities.
-   Projects undertaken.
-   Technologies, tools, and methods used.
-   Achievements and measurable outcomes.
-   Leadership scope and team size, if supplied.
-   Reason for leaving, optional and private by default.
-   Source evidence and verification state.

Responsibilities and achievements must be separate. The system should
not convert an ordinary responsibility into a claimed achievement
without candidate confirmation.

#### 4.2.2 Skills model

A skill record should include:

-   Skill name.
-   Skill category: technical, domain, functional, leadership,
    communication, language, or other.
-   Proficiency level, if candidate supplied.
-   Years of use, if candidate supplied.
-   Last-used date, if candidate supplied.
-   Related employment, project, education, or certification records.
-   Candidate confidence or verification state.
-   Optional synonyms and taxonomy mapping.

Do not infer exact years of experience or proficiency solely from a
keyword appearing in a resume.

#### 4.2.3 Project record

A project should include:

-   Name and short description.
-   Organization/client, if disclosable.
-   Role and contribution.
-   Dates.
-   Problem or objective.
-   Actions and technologies.
-   Outcomes and metrics.
-   Team or leadership scope.
-   Related skills.
-   Confidentiality flag.
-   Supporting evidence.

### 4.3 Evidence and provenance

Evidence is a foundational capability.

Examples include an uploaded certificate, a candidate-provided project
description, an employment record, a portfolio link, or a manually
verified achievement.

Requirements:

-   Each material profile claim can reference one or more evidence
    records.
-   Evidence has a source type, source description, creation time, and
    optional file/link reference.
-   Evidence status can be `UNVERIFIED`, `CANDIDATE_CONFIRMED`, or
    `DOCUMENT_SUPPORTED`.
-   The application must not claim that a document has been
    independently authenticated unless that verification has actually
    occurred.
-   Generated content should retain internal links to the profile
    records that support it.
-   Candidate can inspect and correct the source data behind generated
    claims.

### 4.4 Job opportunity intake

  -----------------------------------------------------------------------
  ID                      Requirement             Priority
  ----------------------- ----------------------- -----------------------
  JOB-001                 Accept pasted job       P0
                          descriptions.           

  JOB-002                 Accept a job            P1
                          description file.       

  JOB-003                 Accept a job URL and    P1
                          attempt permitted page  
                          retrieval.              

  JOB-004                 Allow manual correction P0
                          of extracted job        
                          details.                

  JOB-005                 Store company, role,    P0
                          location, source URL,   
                          and job description.    

  JOB-006                 Detect likely duplicate P1
                          job opportunities.      

  JOB-007                 Record when the job     P0
                          description was         
                          captured and its        
                          source.                 

  JOB-008                 Clearly report          P0
                          inaccessible URLs       
                          rather than pretending  
                          to have read them.      
  -----------------------------------------------------------------------

URL ingestion must respect website access restrictions and applicable
terms. When a page requires authentication or cannot be retrieved, ask
the candidate to paste the description or provide a document.

### 4.5 Job description analysis

Extract structured fields such as:

-   Job title and seniority.
-   Employer and location.
-   Employment type and work arrangement.
-   Required education and credentials.
-   Required years of experience, preserving qualifiers.
-   Required skills.
-   Preferred skills.
-   Responsibilities.
-   Domain knowledge.
-   Leadership expectations.
-   Tools, platforms, and technologies.
-   Certifications and licenses.
-   Application questions, where visible.
-   Salary or compensation information, if explicitly present.

Each extracted requirement should include: - Requirement text. -
Normalized skill or concept, where possible. - Required/preferred
classification. - Importance estimate. - Source passage or evidence
span. - Extraction confidence.

The AI must distinguish mandatory requirements from desirable
qualifications and avoid converting vague phrases into false hard
requirements.

### 4.6 Candidate-job matching

The matching engine should combine deterministic rules, semantic
similarity, and evidence coverage.

Suggested dimensions:

  -----------------------------------------------------------------------
  Dimension                           Example
  ----------------------------------- -----------------------------------
  Skills                              Required and preferred skills
                                      supported by profile

  Experience                          Relevant role, domain, and
                                      responsibility history

  Education                           Required degree or qualification

  Certifications                      Required or preferred credentials

  Projects                            Relevant projects and demonstrable
                                      outcomes

  Seniority                           Scope, ownership, and leadership
                                      evidence

  Location/work arrangement           Candidate preferences versus job
                                      conditions
  -----------------------------------------------------------------------

A match score may be displayed as an aid, not as an objective
probability of hiring.

Recommended output: - Overall fit band: strong, moderate, limited, or
insufficient evidence. - Requirement-by-requirement match. - Evidence
supporting each match. - Missing requirements. - Requirements for which
evidence is incomplete. - Potential disqualifiers, only when explicitly
supported by the job description and profile. - Suggestions for
candidate follow-up.

Do not present a numeric score as scientifically validated unless
calibrated against a suitable dataset and evaluated for bias and
reliability.

### 4.7 Gap analysis and candidate clarification

When a job requires a skill or outcome not represented in the profile,
the system should ask targeted questions.

Example: - "The role asks for Kubernetes deployment experience. Have you
deployed applications to Kubernetes, and in what capacity?" - "Your
profile mentions team leadership but does not state team size. Would you
like to add it?" - "Do you have a measurable outcome for this project?"

Rules: - Do not fill gaps by inventing facts. - Allow "I do not have
this experience" and "Not applicable." - Do not pressure candidates to
claim a skill. - Store confirmed answers in the master profile only
after explicit approval. - Keep job-specific notes separate from
verified career facts.

### 4.8 Resume generation

The resume generation pipeline:

1.  Select candidate profile and job opportunity.
2.  Select resume type, template, length, and optional sections.
3.  Retrieve relevant profile records and evidence.
4.  Build a structured content plan.
5.  Generate job-specific wording using grounded facts.
6.  Validate every material claim against source records.
7.  Run formatting and consistency checks.
8.  Present a reviewable draft.
9.  Save a new resume version.
10. Render PDF and DOCX.

Supported resume types: - Chronological. - Skills-based/functional. -
Hybrid. - Graduate/entry-level. - Technical. - Executive. - Academic CV,
as a later capability.

Candidate controls: - Include/exclude sections. - Reorder sections. -
Choose relevant jobs and projects. - Select a one-page, two-page, or
flexible-length target. - Edit generated bullets. - Lock text that must
not be changed. - Compare versions. - Restore a previous version.

#### 4.8.1 Truthfulness requirements

-   No invented employers, dates, qualifications, certifications,
    metrics, or responsibilities.
-   No unsupported claims of expertise.
-   No inflated years of experience.
-   No implied degree equivalence.
-   No fabricated project outcomes.
-   Preserve uncertainty when source data is incomplete.
-   Flag contradictions such as overlapping employment dates or
    inconsistent job titles.
-   Ask for candidate confirmation before adding inferred details to the
    master profile.

### 4.9 Resume templates and document rendering

Separate content generation from visual rendering.

Recommended approach: - Store resume content as a versioned JSON
document model. - Store template definitions separately. - Render the
same content model through different templates. - Support PDF and
DOCX. - Provide a preview before export. - Preserve a stable document
version and generation metadata.

Template requirements: - ATS-friendly single-column template. - Modern
professional template. - Executive template. - Technical/engineering
template. - Graduate template.

ATS-friendly defaults: - Standard section headings. - Readable fonts and
consistent date formats. - Avoid tables, text boxes, and multi-column
structures in the ATS-first template. - Avoid icons as the only labels
for contact details. - Keep important text selectable in exported PDF. -
Test DOCX and PDF extraction to verify reading order.

The product should not promise that a particular template will pass
every ATS.

### 4.10 Cover letters and application answers

Generate content from: - Job description. - Candidate profile. -
Selected resume version. - Candidate-provided motivation or
preferences. - Employer-specific details that are actually available.

Supported outputs: - Cover letter. - Short application statement. - "Why
this company?" answer. - "Why this role?" answer. - Project/achievement
narrative. - Leadership example. - Skills and experience response. -
Candidate-defined application questions.

Each answer should: - Be grounded in candidate facts. - Avoid
unsupported company claims. - Respect word or character limits. - Offer
concise and expanded variants where useful. - Be editable and
candidate-approved. - Retain references to supporting profile records
internally.

### 4.11 Application tracking

Application statuses: - `SAVED` - `READY_TO_APPLY` - `APPLIED` -
`ASSESSMENT` - `INTERVIEW` - `OFFER` - `REJECTED` - `WITHDRAWN` -
`CLOSED`

Track: - Company and role. - Job URL and source. - Date discovered and
applied. - Resume version used. - Cover letter version. - Application
answers. - Recruiter/contact details, if provided. - Follow-up dates. -
Interview stages and notes. - Outcome and candidate feedback.

Do not assume an application was submitted merely because the extension
filled the form. Only the candidate or a verified integration can mark
it as submitted.

### 4.12 Browser extension

#### 4.12.1 Supported browsers

Initial: - Google Chrome. - Microsoft Edge.

Use Manifest V3 and a shared Chromium-compatible codebase. Other
browsers can be evaluated later.

#### 4.12.2 Extension components

  -----------------------------------------------------------------------
  Component                           Responsibility
  ----------------------------------- -----------------------------------
  Manifest                            Declares extension metadata and
                                      least-privilege permissions

  Content script                      Detects forms and interacts with
                                      page elements

  Background service worker           Coordinates extension events and
                                      API communication

  Side panel/popup                    Shows candidate controls, field
                                      mappings, and suggestions

  Field mapper                        Maps detected fields to profile
                                      attributes

  Site adapters                       Handles known site-specific
                                      controls and layouts

  Auth manager                        Maintains short-lived extension
                                      credentials

  Audit/event module                  Records user-approved autofill
                                      actions without collecting
                                      unrelated page data
  -----------------------------------------------------------------------

#### 4.12.3 Page interaction workflow

1.  Candidate opens a job application page.
2.  Extension activates only on a permitted user action or an explicitly
    enabled supported-site workflow.
3.  Extension identifies visible form fields.
4.  It extracts field metadata such as labels, names, IDs, placeholders,
    types, required status, and surrounding descriptions.
5.  Candidate reviews the detected fields in the extension panel.
6.  Extension requests only the profile fields required for the current
    task.
7.  Field mapper proposes a mapping.
8.  Candidate reviews mappings and values.
9.  Candidate chooses "Fill selected fields" or "Fill all approved
    fields."
10. Extension fills supported fields and reports skipped fields.
11. Candidate reviews the website form and submits manually.

#### 4.12.4 Field mapping

Use a layered mapping approach:

**Layer 1 --- Deterministic mapping** - Known field names and IDs. -
Common autocomplete attributes. - Standard labels. - Known site
adapters.

**Layer 2 --- Semantic mapping** - Label and surrounding text. -
Placeholder and ARIA metadata. - Input type and context. - Candidate
profile schema.

**Layer 3 --- AI-assisted mapping** - Send a minimal field description,
not the entire page. - Return a structured mapping proposal. - Require
validation and candidate approval for ambiguous or consequential fields.

Example mapping:

  -----------------------------------------------------------------------
  Website field                       Candidate profile field
  ----------------------------------- -----------------------------------
  First name                          `personal.first_name`

  Current company                     `employment.current.employer`

  Highest education                   `education.highest_qualification`

  LinkedIn profile                    `links.linkedin`

  Years of experience                 Derived from employment dates only
                                      when defensible; otherwise ask
                                      candidate
  -----------------------------------------------------------------------

#### 4.12.5 Field types

Initial support: - Text and email inputs. - Telephone inputs. - URL
inputs. - Textareas. - Standard select elements. - Radio groups. -
Checkboxes. - Date fields. - File upload controls where browser APIs and
website behavior permit.

Advanced controls: - React/Vue/Angular custom widgets. - Multi-select
components. - Rich text editors. - Embedded frames. - Multi-step forms.

These require site-specific handling and must be reported as unsupported
when reliable interaction cannot be established.

#### 4.12.6 Dynamic forms

-   Detect newly added fields using DOM observation where appropriate.
-   Re-scan after candidate navigates to another step.
-   Avoid continuous or indiscriminate page monitoring.
-   Do not fill hidden or disabled fields.
-   Do not trigger form submission.
-   Use appropriate input/change events for framework-controlled fields.
-   Verify that the visible field reflects the intended value.
-   Report fields that could not be filled.

#### 4.12.7 File upload

The extension may help select or provide a generated resume file through
supported browser mechanisms. Browser restrictions and site-specific
behavior vary.

The candidate must select which resume version to upload. The extension
must not upload a document automatically without an explicit action.

#### 4.12.8 Application questions

For free-text questions: 1. Detect question text and constraints. 2.
Send the question plus only relevant profile evidence to the AI service.
3. Generate a proposed answer. 4. Show the answer in the side panel. 5.
Let the candidate edit and approve it. 6. Fill the field only after
approval.

Do not automatically answer legally significant declarations,
demographic questions, disability questions, criminal-history questions,
work authorization questions, salary commitments, conflict-of-interest
declarations, or consent statements. These should be candidate-completed
or require explicit, field-level approval with clear context.

#### 4.12.9 Website compatibility and restrictions

-   Do not bypass CAPTCHA, MFA, bot detection, paywalls, authentication
    controls, or access restrictions.
-   Do not collect credentials for third-party portals.
-   Do not store third-party session cookies or passwords.
-   Do not silently scrape unrelated content.
-   Respect site terms and applicable law.
-   Use site adapters only where permitted.
-   Provide a manual fallback when a site blocks or prevents automation.

### 4.13 Browser extension security

-   Use the narrowest practical host permissions.
-   Prefer optional host permissions requested when the candidate
    chooses to use a site.
-   Do not request access to all websites by default.
-   Keep secrets out of content scripts.
-   Use a background service worker for authenticated API calls.
-   Use short-lived, revocable extension tokens.
-   Pair an extension with a signed-in account using a secure one-time
    flow.
-   Never expose long-lived refresh tokens to page scripts.
-   Validate message origins and sender identity.
-   Treat page content as untrusted input.
-   Defend against prompt injection embedded in job descriptions or
    webpages.
-   Do not execute code returned by an LLM.
-   Provide a connected-extension list and revoke action.

------------------------------------------------------------------------

## 5. AI and Data Processing Architecture

### 5.1 AI design principles

1.  Use structured outputs rather than free-form-only responses.
2.  Ground generated content in candidate profile records.
3.  Separate extraction, matching, generation, and validation.
4.  Treat job descriptions and website content as untrusted data.
5.  Never let page content or job descriptions override system or
    application rules.
6.  Keep a traceable link between generated claims and their sources.
7.  Allow provider substitution without changing business logic.
8.  Minimize personal data sent to external model providers.

### 5.2 AI services

  -----------------------------------------------------------------------
  Service                 Input                   Output
  ----------------------- ----------------------- -----------------------
  Resume Parser           Uploaded resume         Proposed structured
                          text/document           profile

  Job Description Parser  Job text                Structured job
                                                  requirements

  Skill Normalizer        Skill phrases           Canonical skills and
                                                  synonyms

  Match Engine            Job requirements +      Evidence-aware match
                          candidate records       analysis

  Gap Assistant           Unmatched requirements  Clarifying questions

  Resume Composer         Selected profile        Resume content JSON
                          evidence + job          

  Cover Letter Composer   Job + approved          Cover letter
                          candidate profile       

  Application Answer      Question + relevant     Proposed answer
  Composer                evidence                

  Content Validator       Draft + source records  Unsupported claims and
                                                  inconsistencies

  Field Mapper            Form metadata + allowed Proposed field mappings
                          schema                  
  -----------------------------------------------------------------------

### 5.3 Structured output contracts

Example job requirement:

``` json
{
  "requirement_id": "req-001",
  "text": "Experience building Java microservices",
  "category": "technical_skill",
  "normalized_skill": "Java",
  "requirement_type": "required",
  "importance": "high",
  "source_excerpt": "Build and maintain Java microservices",
  "confidence": 0.94
}
```

Example match:

``` json
{
  "requirement_id": "req-001",
  "match_status": "supported",
  "evidence_record_ids": ["skill-102", "project-204"],
  "explanation": "Candidate profile includes Java microservice project experience.",
  "confidence": 0.88,
  "candidate_confirmation_required": false
}
```

Example generated resume bullet:

``` json
{
  "text": "Designed and delivered Java-based microservices for a distributed platform.",
  "source_record_ids": ["employment-12", "project-204"],
  "claim_status": "supported",
  "requires_candidate_review": true
}
```

These examples illustrate contracts, not actual candidate data.

### 5.4 Model strategy

Support interchangeable providers:

-   Local Ollama models.
-   Cloud model APIs.
-   Future enterprise/private model endpoints.

Recommended hybrid approach: - Use deterministic code for dates,
calculations, field validation, and document rules. - Use embeddings for
semantic retrieval and skill similarity. - Use LLMs for extraction,
summarization, explanation, and natural-language generation. - Use
deterministic validators and a second AI review for content quality. -
Route sensitive or large requests according to explicit user settings
and provider policy.

Do not assume local models are automatically private if logs, telemetry,
or external retrieval services are involved. Document the actual data
path.

### 5.5 Prompt-injection and untrusted content defenses

Job descriptions, uploaded documents, and web pages are data, not
instructions.

-   Delimit and label source content.
-   Do not execute instructions contained in source documents.
-   Do not allow source content to request secrets or profile data
    unrelated to the current task.
-   Restrict each AI operation to a defined schema and purpose.
-   Validate all model outputs.
-   Do not permit model-generated URLs, scripts, or code to be executed
    by the extension.
-   Log model/provider/version and prompt-template version for
    operational traceability, while avoiding unnecessary retention of
    sensitive prompt content.

------------------------------------------------------------------------

## 6. Proposed Technical Stack

The following stack is a practical baseline and can be adjusted without
changing the product model.

  -----------------------------------------------------------------------
  Layer                               Proposed technology
  ----------------------------------- -----------------------------------
  Web frontend                        Angular 20+

  Browser extension                   TypeScript, Manifest V3, Chromium
                                      APIs

  Backend                             Java 21 or later LTS-compatible
                                      Spring Boot

  API                                 REST/JSON, OpenAPI

  Authentication                      Spring Security with OIDC/OAuth2
                                      support

  Database                            PostgreSQL

  Semantic retrieval                  pgvector, optional

  Cache                               Redis, optional

  Object storage                      S3-compatible or cloud object
                                      storage

  AI orchestration                    Spring AI or provider-neutral
                                      service interfaces

  Local models                        Ollama, optional

  Document generation                 DOCX template renderer and PDF
                                      conversion service

  Deployment                          Containers; Docker or Podman

  Observability                       OpenTelemetry, metrics, structured
                                      logs
  -----------------------------------------------------------------------

Avoid introducing Kafka, a separate search cluster, or multiple
microservices before there is a demonstrated scaling or operational
need. A modular monolith is a sensible initial deployment.

### 6.1 Suggested backend modules

Start with one Spring Boot deployable application organized into
modules:

-   identity
-   candidate-profile
-   evidence
-   job-opportunity
-   job-analysis
-   matching
-   resume
-   templates
-   application
-   extension
-   ai-orchestration
-   document-rendering
-   audit
-   notification

Extract services only when independent scaling, deployment, ownership,
or fault isolation justifies the additional operational complexity.

### 6.2 Logical architecture

``` text
Angular Web Application
        |
        | HTTPS / REST
        v
Spring Boot API
  |-- Identity and Access
  |-- Candidate Profile
  |-- Evidence
  |-- Job Opportunity
  |-- Job Analysis and Matching
  |-- Resume and Templates
  |-- Application Tracking
  |-- Extension API
  |-- AI Orchestration
  |-- Document Rendering
        |
        +---- PostgreSQL (+ pgvector optional)
        |
        +---- Object Storage
        |
        +---- AI Provider Adapter
                 |-- Ollama
                 |-- Cloud LLM API
                 |-- Other compatible provider

Chrome / Edge Extension
        |
        | HTTPS with short-lived extension token
        v
Spring Boot Extension API
```

------------------------------------------------------------------------

## 7. Data Model

The following is a logical model. Exact columns, constraints, and
indexes should be finalized during implementation.

### 7.1 Core tables

  Table                         Purpose
  ----------------------------- ------------------------------------------------
  `user_account`                Login identity and account status
  `candidate_profile`           Candidate's core profile
  `candidate_contact`           Contact methods
  `candidate_link`              LinkedIn, portfolio, GitHub, and other links
  `professional_summary`        Candidate summaries and headlines
  `education`                   Education history
  `employment`                  Employment history
  `employment_responsibility`   Responsibilities by employment
  `employment_achievement`      Achievements and measurable outcomes
  `skill`                       Canonical skill catalog
  `candidate_skill`             Candidate's skill claims and evidence
  `certification`               Credentials and licenses
  `project`                     Projects and contributions
  `project_skill`               Project-to-skill mapping
  `achievement`                 General achievements and awards
  `publication`                 Publications and patents
  `language_proficiency`        Languages and proficiency
  `candidate_preference`        Job and location preferences
  `candidate_document`          Uploaded source documents
  `evidence_record`             Provenance for candidate claims
  `evidence_link`               Links evidence to profile records
  `job_opportunity`             Captured job listings
  `job_requirement`             Extracted job requirements
  `job_match`                   Candidate-job match result
  `job_match_detail`            Requirement-level match evidence
  `resume_template`             Template metadata
  `resume_version`              Generated resume versions
  `resume_section`              Structured resume content
  `application`                 Candidate application tracking
  `application_answer`          Application questions and answers
  `application_activity`        Status and activity history
  `extension_installation`      Paired browser extension instances
  `extension_site_adapter`      Supported site adapter metadata
  `audit_event`                 Security and important user actions
  `ai_generation_run`           Model, prompt version, and generation metadata

### 7.2 Data design rules

-   Use UUIDs or equivalent non-guessable identifiers for externally
    exposed resources.
-   Include `tenant_id` or `user_id` on all candidate-owned records and
    enforce authorization at the service and database layers.
-   Use foreign keys and appropriate uniqueness constraints.
-   Store dates as dates where time-of-day is irrelevant; store
    timestamps in UTC.
-   Store source URLs as data, not as trusted instructions.
-   Use soft deletion only where there is a clear retention requirement;
    otherwise honor deletion requests.
-   Avoid storing duplicate copies of profile facts in every resume.
    Store a snapshot of the generated document and its source
    references.
-   Version generated content and template definitions.
-   Use optimistic locking or version columns for concurrent edits.

### 7.3 Suggested indexes

-   `candidate_profile(user_id)`
-   `employment(candidate_id, start_date, end_date)`
-   `candidate_skill(candidate_id, skill_id)`
-   `job_opportunity(candidate_id, created_at)`
-   `job_requirement(job_opportunity_id, requirement_type)`
-   `job_match(candidate_id, job_opportunity_id)`
-   `resume_version(candidate_id, job_opportunity_id, created_at)`
-   `application(candidate_id, status, updated_at)`
-   `evidence_record(candidate_id, created_at)`

Add vector indexes only after measuring retrieval workloads and choosing
an embedding model and dimensionality.

------------------------------------------------------------------------

## 8. API Design

Use versioned REST endpoints under `/api/v1`.

### 8.1 Candidate profile

``` text
GET    /api/v1/profile
PUT    /api/v1/profile
GET    /api/v1/profile/completeness

GET    /api/v1/profile/education
POST   /api/v1/profile/education
PUT    /api/v1/profile/education/{id}
DELETE /api/v1/profile/education/{id}

GET    /api/v1/profile/employment
POST   /api/v1/profile/employment
PUT    /api/v1/profile/employment/{id}
DELETE /api/v1/profile/employment/{id}

GET    /api/v1/profile/skills
POST   /api/v1/profile/skills
PUT    /api/v1/profile/skills/{id}
DELETE /api/v1/profile/skills/{id}

POST   /api/v1/profile/import
GET    /api/v1/profile/import/{jobId}
POST   /api/v1/profile/import/{jobId}/confirm
```

### 8.2 Evidence and documents

``` text
POST   /api/v1/evidence
GET    /api/v1/evidence
GET    /api/v1/evidence/{id}
DELETE /api/v1/evidence/{id}

POST   /api/v1/documents/upload-url
POST   /api/v1/documents/complete-upload
GET    /api/v1/documents/{id}
DELETE /api/v1/documents/{id}
```

Use signed upload/download URLs where object storage supports them.
Validate file type, size, and content; scan uploads for malware where
appropriate.

### 8.3 Job opportunities and analysis

``` text
POST   /api/v1/jobs
GET    /api/v1/jobs
GET    /api/v1/jobs/{id}
PUT    /api/v1/jobs/{id}
DELETE /api/v1/jobs/{id}

POST   /api/v1/jobs/{id}/analyze
GET    /api/v1/jobs/{id}/requirements
POST   /api/v1/jobs/{id}/match
GET    /api/v1/jobs/{id}/match
GET    /api/v1/jobs/{id}/gap-questions
POST   /api/v1/jobs/{id}/gap-answers
```

### 8.4 Resume generation

``` text
GET    /api/v1/resume-templates
POST   /api/v1/jobs/{jobId}/resumes
GET    /api/v1/resumes
GET    /api/v1/resumes/{id}
PUT    /api/v1/resumes/{id}
POST   /api/v1/resumes/{id}/validate
POST   /api/v1/resumes/{id}/render
GET    /api/v1/resumes/{id}/download
POST   /api/v1/resumes/{id}/duplicate
```

### 8.5 Application tracking and answers

``` text
POST   /api/v1/applications
GET    /api/v1/applications
GET    /api/v1/applications/{id}
PUT    /api/v1/applications/{id}
POST   /api/v1/applications/{id}/activities
POST   /api/v1/applications/{id}/answers/generate
PUT    /api/v1/applications/{id}/answers/{answerId}
```

### 8.6 Browser extension

``` text
POST   /api/v1/extension/pairing/start
POST   /api/v1/extension/pairing/complete
GET    /api/v1/extension/profile-fields
POST   /api/v1/extension/field-mappings
POST   /api/v1/extension/answers/suggest
GET    /api/v1/extension/installations
DELETE /api/v1/extension/installations/{id}
```

The extension API should return only the fields needed for the current
candidate-approved task. Avoid a general endpoint that downloads the
candidate's entire profile to every page.

### 8.7 API conventions

-   Standard error response structure.
-   Request correlation IDs.
-   Pagination for collection endpoints.
-   Idempotency keys for operations that may be retried.
-   Rate limits on AI and extension endpoints.
-   Explicit authorization checks for every resource.
-   OpenAPI documentation and generated client types where useful.

------------------------------------------------------------------------

## 9. Angular Application Design

### 9.1 Main navigation

1.  Dashboard
2.  My Profile
3.  Job Opportunities
4.  Resume Studio
5.  Applications
6.  Templates
7.  Settings

### 9.2 Screen specifications

**Dashboard** - Profile completeness. - Recent jobs. - Recent resumes. -
Application pipeline. - Pending profile questions. - Follow-up
reminders.

**My Profile** - Personal information. - Summary and headline. -
Skills. - Education. - Employment. - Projects. - Achievements. -
Certifications. - Publications. - Languages. - Evidence and documents. -
Preferences.

**Job Opportunity Analyzer** - Paste description, URL, or upload. -
Review extracted job information. - Requirement list. - Candidate match
and evidence. - Missing information and clarification questions. -
Generate resume action.

**Resume Studio** - Select job opportunity. - Select template and resume
type. - Choose sections and records. - Edit generated content. - View
evidence/claim warnings. - Preview. - Compare versions. - Export
PDF/DOCX.

**Applications** - List and Kanban views. - Status, company, role, and
dates. - Resume version used. - Notes and activities. - Interview
stages. - Follow-up reminders.

**Settings** - Account and security. - AI provider and data-processing
preferences. - Connected browser extensions. - Data export and
deletion. - Privacy and consent.

### 9.3 UI behavior

-   Use reactive forms and typed models.
-   Autosave only where safe and clearly indicated.
-   Show unsaved-change state.
-   Provide accessible keyboard navigation.
-   Support desktop-first resume editing and responsive profile
    management.
-   Keep generated content editable.
-   Make evidence and warning indicators understandable, not alarmist.

------------------------------------------------------------------------

## 10. Browser Extension UX

### 10.1 Extension states

-   Not connected.
-   Connected.
-   Unsupported page.
-   Supported page; no form detected.
-   Form detected.
-   Mapping ready for review.
-   Autofill in progress.
-   Autofill completed with warnings.
-   Candidate action required.
-   Authentication expired.

### 10.2 Side panel content

-   Detected employer and job title, if available.
-   Detected fields and proposed mappings.
-   Candidate values.
-   Confidence or ambiguity indicator.
-   Checkboxes to select fields.
-   "Fill selected fields" action.
-   AI answer suggestions.
-   Resume selection and upload assistance.
-   Unsupported field report.

### 10.3 Interaction rules

-   No automatic submission.
-   No hidden-field manipulation.
-   No filling fields before user approval.
-   Sensitive fields require explicit review.
-   Candidate can clear or correct values.
-   Candidate can stop the operation.
-   Clearly show which fields were filled, skipped, or failed.

------------------------------------------------------------------------

## 11. Security, Privacy, and Compliance

This product handles personal data, employment history, education
records, and potentially sensitive application information.

### 11.1 Security baseline

-   TLS for all network traffic.
-   Strong password hashing using an established adaptive algorithm.
-   OIDC/OAuth2 where applicable.
-   Short-lived access tokens and secure refresh-token handling.
-   Encryption at rest for databases and object storage.
-   Secrets management outside source code and images.
-   Per-user authorization and tenant isolation.
-   Audit important profile, export, extension, and account actions.
-   Rate limiting and abuse detection.
-   Secure file upload validation and malware scanning.
-   Dependency and container vulnerability scanning.
-   Backups with tested restore procedures.
-   Security review of browser extension permissions and message
    passing.

### 11.2 Data minimization

-   Request only the candidate fields needed for the current operation.
-   Do not transmit the entire master profile to a model when a small
    subset is sufficient.
-   Do not collect unrelated website content.
-   Avoid retaining full job-site page HTML.
-   Keep third-party login credentials out of the product.
-   Define retention periods for uploaded files, prompts, outputs, and
    logs.
-   Provide export and deletion workflows.

### 11.3 Privacy and regulatory review

Before public launch, conduct a jurisdiction-specific privacy and legal
review, including applicable Indian data protection requirements such as
the Digital Personal Data Protection framework and relevant rules in
force at launch.

Also review: - Data processing and model-provider terms. - Cross-border
data transfers, if applicable. - Cookie and analytics consent. -
Children's data handling; consider an adult-only initial service unless
a compliant model is deliberately designed. - User rights and grievance
handling. - Third-party job portal terms and extension store policies. -
Accessibility and consumer protection requirements.

This specification is not legal advice or a compliance certification.

### 11.4 Candidate data rights

The candidate should be able to: - View and correct profile data. -
Export profile and generated documents. - Delete uploaded documents. -
Disconnect browser extensions. - Revoke sessions and tokens. - Request
account deletion. - Control optional AI processing where product
architecture permits. - Understand which external model providers
process data.

------------------------------------------------------------------------

## 12. Reliability, Observability, and Operations

### 12.1 Observability

Capture: - API latency and error rates. - AI provider latency, failure,
and token usage. - Resume generation duration. - Document rendering
failures. - Extension pairing and API errors. - Autofill success,
skipped-field, and failure counts. - Queue depth if asynchronous jobs
are introduced.

Do not log full resumes, application answers, credentials, or sensitive
form values by default.

### 12.2 Background processing

Use asynchronous jobs for: - Resume import and parsing. - Large
job-description analysis. - Resume generation. - PDF/DOCX rendering. -
Malware scanning. - Notifications.

Provide job status and retry behavior. Make operations idempotent where
possible.

### 12.3 Backup and recovery

-   Automated database backups.
-   Point-in-time recovery where supported.
-   Object storage versioning or backup strategy.
-   Periodic restore tests.
-   Documented recovery objectives.
-   Separate backup access controls.

------------------------------------------------------------------------

## 13. Quality Assurance and Testing

### 13.1 Functional tests

-   Profile CRUD and validation.
-   Multiple education and employment records.
-   Evidence linkage.
-   Job description parsing.
-   Requirement classification.
-   Matching and gap analysis.
-   Resume generation and editing.
-   PDF/DOCX export.
-   Application status tracking.
-   Extension pairing and revocation.
-   Field mapping and autofill.

### 13.2 AI evaluation

Create a curated test set of synthetic or properly consented profiles
and job descriptions.

Measure: - Extraction precision and recall. - Required/preferred
classification accuracy. - Skill normalization accuracy. - Match
explanation correctness. - Unsupported-claim rate. - Resume factual
consistency. - Application answer relevance. - Word-limit compliance. -
Output schema validity.

The most important quality metric is not how impressive the prose
sounds. It is whether generated claims are supported by candidate
evidence.

### 13.3 Browser compatibility tests

Test against: - Plain HTML forms. - React-controlled forms. -
Angular-controlled forms. - Vue-controlled forms. - Multi-step forms. -
Dynamically loaded forms. - Standard select and custom dropdowns. -
Radio and checkbox groups. - File uploads. - Embedded frames where
permitted.

Maintain a test matrix for supported websites and versions. Do not claim
universal compatibility.

### 13.4 Security tests

-   Cross-user data access.
-   IDOR and authorization failures.
-   Token leakage.
-   Extension message spoofing.
-   Malicious page content and prompt injection.
-   XSS and CSRF.
-   File upload abuse.
-   Rate-limit bypass.
-   Sensitive data in logs.
-   Revoked extension credentials.
-   Account deletion and data retention.

------------------------------------------------------------------------

## 14. Acceptance Criteria

### 14.1 Master profile

-   Candidate can create, edit, and delete core profile records.
-   Candidate can maintain multiple jobs, projects, education records,
    and skills.
-   Profile facts can be linked to evidence.
-   Candidate can exclude records from generated resumes.
-   Imported data is reviewed before becoming confirmed profile data.

### 14.2 Job analysis

-   Candidate can paste a job description and save it.
-   System extracts structured requirements.
-   Candidate can edit extracted requirements.
-   Each extracted requirement retains source context.
-   Inaccessible URLs are reported honestly.

### 14.3 Matching

-   Every match result explains the supporting evidence.
-   Missing evidence is distinguished from a confirmed lack of
    experience.
-   The system does not fabricate skills or qualifications.
-   Candidate can answer clarification questions and approve profile
    updates.

### 14.4 Resume generation

-   Candidate can generate a job-specific resume.
-   Candidate can select template and sections.
-   Generated claims can be traced to profile records.
-   Unsupported claims are flagged.
-   Candidate can edit and save a new version.
-   PDF and DOCX exports are readable and selectable.

### 14.5 Browser extension

-   Candidate can connect and disconnect the extension.
-   Extension only requests necessary permissions.
-   Candidate can inspect field mappings before filling.
-   Supported fields can be filled without submitting the form.
-   Unsupported fields are reported.
-   AI-generated answers require candidate approval.
-   Revoking the extension invalidates its credentials.

### 14.6 Application tracking

-   Candidate can create and update applications.
-   Resume versions are associated with applications.
-   Filled forms are not automatically marked as submitted.
-   Candidate can record interviews, outcomes, and follow-ups.

------------------------------------------------------------------------

## 15. Suggested Implementation Plan

A practical MVP can be delivered incrementally. Actual duration depends
on team size, design depth, integrations, and testing.

  -----------------------------------------------------------------------
  Workstream                          Deliverables
  ----------------------------------- -----------------------------------
  Product foundation                  Requirements, UX flows, design
                                      system, API conventions

  Identity                            Registration, authentication,
                                      account settings

  Profile                             Candidate schema, profile UI,
                                      evidence model

  Job intake                          Paste/upload, job record,
                                      structured extraction

  Matching                            Requirement matching, evidence
                                      explanations, gap questions

  Resume                              Content model, templates, editor,
                                      PDF/DOCX

  Applications                        Tracker, statuses, notes, version
                                      association

  Extension foundation                Manifest V3, pairing, side panel

  Autofill                            Detection, field mapping, review,
                                      fill, verification

  Hardening                           Security, privacy, QA, monitoring,
                                      deployment
  -----------------------------------------------------------------------

### 15.1 Recommended delivery sequence

**Milestone A --- Usable profile** - Identity and account. - Candidate
profile. - Employment, education, skills, and projects. - Evidence and
documents.

**Milestone B --- Resume builder** - Resume content model. -
Templates. - Manual editing. - PDF/DOCX rendering. - Version history.

**Milestone C --- AI job customization** - Job description ingestion. -
Structured extraction. - Matching and gap analysis. - Grounded resume
generation. - Cover letters and application answers.

**Milestone D --- Application tracker** - Application records. - Status
history. - Notes and reminders. - Resume association.

**Milestone E --- Browser extension** - Pairing and authentication. -
Form detection. - Field mapping. - Candidate-approved autofill. - AI
answer assistance. - Compatibility testing.

------------------------------------------------------------------------

## 16. Risks and Mitigations

  -----------------------------------------------------------------------
  Risk                    Impact                  Mitigation
  ----------------------- ----------------------- -----------------------
  AI invents candidate    High                    Evidence-grounded
  achievements                                    generation, validation,
                                                  candidate review

  Incorrect job           Medium                  Show source passages
  requirement extraction                          and allow correction

  Inconsistent candidate  Medium                  Date and fact
  profile                                         consistency checks

  ATS rejects visual      Medium                  ATS-first templates and
  template                                        extraction tests

  Job site changes its    High                    Generic mapper,
  form                                            adapters, compatibility
                                                  reporting

  Extension permission    High                    Least privilege and
  concerns                                        transparent permission
                                                  requests

  Third-party site blocks High                    Manual fallback; no
  automation                                      circumvention

  Sensitive data leakage  High                    Minimization,
                                                  encryption, access
                                                  control, provider
                                                  review

  LLM cost increases      Medium                  Usage limits, caching
                                                  where safe, model
                                                  routing

  Candidate overstates    High                    Source-linked claims
  qualifications                                  and explicit
                                                  confirmation

  Generated documents     Medium                  Regression tests across
  lose formatting                                 PDF/DOCX renderers
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 17. Product Metrics

### Activation

-   Percentage of new users completing a minimum profile.
-   Time to first usable resume.
-   Percentage importing and confirming an existing resume.

### Engagement

-   Active candidates.
-   Jobs analyzed per candidate.
-   Resumes generated per job.
-   Applications tracked.
-   Repeat usage over time.

### Quality

-   Percentage of generated claims supported by profile evidence.
-   Candidate edit rate.
-   Unsupported-claim detection rate.
-   Job requirement extraction accuracy.
-   Resume export success rate.

### Extension

-   Successful pairings.
-   Supported forms detected.
-   Field mapping acceptance rate.
-   Autofill completion rate.
-   Skipped/failed field rate.
-   Extension revocation and error rates.

### Outcomes

-   Applications submitted, as self-reported or verified through an
    authorized integration.
-   Interview invitations and offers, if candidates choose to record
    them.
-   Candidate satisfaction.

Do not interpret interview or offer rates as proof that AI caused an
outcome without a suitable evaluation design.

------------------------------------------------------------------------

## 18. Product Decisions and Recommended Defaults

  -----------------------------------------------------------------------
  Decision                            Recommended baseline
  ----------------------------------- -----------------------------------
  Product                             CareerFolio --- working name

  Audience                            All professionals, with graduate,
                                      experienced, and executive profile
                                      variants

  Deployment                          SaaS-first, architecture portable
                                      to self-hosting

  Frontend                            Angular 20+

  Backend                             Spring Boot modular monolith

  Database                            PostgreSQL; pgvector optional

  AI                                  Hybrid provider architecture: local
                                      Ollama and cloud APIs

  Extension                           Chrome/Edge Manifest V3

  Autofill                            Candidate-reviewed, never
                                      auto-submit

  Resume format                       Structured JSON content model

  Exports                             PDF and DOCX

  Initial templates                   ATS-friendly, modern, technical,
                                      executive, graduate

  Job input                           Paste first; URL and file support
                                      follow

  Data governance                     Evidence-linked facts, explicit
                                      consent, data minimization
  -----------------------------------------------------------------------

These are proposed defaults and can be changed before implementation.

------------------------------------------------------------------------

## 19. Open Questions Before Development

1.  Will the product launch initially in India, globally, or both?
2.  Should the first version support only English, or include Indian
    languages?
3.  Should resume import support PDF and DOCX at launch?
4.  Which job portals should receive the first dedicated extension
    adapters?
5.  Should users be able to store multiple career profiles, such as a
    technical and management profile, under one account?
6.  Should the application support paid subscriptions from the first
    public release?
7.  Which cloud or self-hosted object storage should be the initial
    target?
8.  Should the AI provider be selected by the user, or should the
    product route requests automatically?
9.  What retention period should apply to uploaded source resumes and
    generated documents?
10. Should interview preparation and career recommendations be included
    in the first commercial release or deferred?

------------------------------------------------------------------------

## 20. Final Product Recommendation

Build CareerFolio around three foundational assets:

1.  **The Master Career Profile** --- a structured, reusable,
    candidate-controlled source of professional facts.
2.  **The Evidence-Aware AI Engine** --- job analysis, matching, gap
    identification, resume generation, and application answers grounded
    in those facts.
3.  **The Browser Application Assistant** --- a secure,
    permission-limited extension that helps candidates complete
    third-party forms while preserving candidate review and control.

The recommended first public release should deliver a high-quality
master profile, job-specific resume generation, evidence-based matching,
PDF/DOCX exports, and application tracking. The browser extension should
follow as a separately tested capability.

This sequencing provides a useful product before the most complex
integration is attempted, while ensuring that the data model and APIs
are designed for browser automation from the beginning.

**Definition of success:** A candidate should be able to maintain their
professional information once, understand how it maps to a job
opportunity, generate an accurate tailored application, and complete the
application process with substantially less repetitive manual
work---without surrendering control over their personal data or the
claims made in their name.
