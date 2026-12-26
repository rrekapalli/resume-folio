package com.careerfolio.resume;

import com.careerfolio.Ids;
import com.careerfolio.Jsons;
import com.careerfolio.audit.AuditService;
import com.careerfolio.profile.ProfileService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ResumeService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final ProfileService profiles;
    private final AuditService audit;

    public ResumeService(JdbcTemplate jdbc, ObjectMapper mapper, ProfileService profiles, AuditService audit) {
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.profiles = profiles;
        this.audit = audit;
    }

    public List<Map<String, Object>> templates() {
        return jdbc.query("SELECT id, name, kind, ats_first, version FROM resume_template ORDER BY name", (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("name", rs.getString("name"));
            row.put("kind", rs.getString("kind"));
            row.put("atsFirst", rs.getBoolean("ats_first"));
            row.put("version", rs.getInt("version"));
            return row;
        });
    }

    public List<Map<String, Object>> list(String accountId) {
        return jdbc.query("""
                SELECT r.id, r.name, r.job_opportunity_id, r.default_branch, r.updated_at,
                       b.tip_commit_id
                FROM resume_repo r
                LEFT JOIN resume_branch b ON b.repo_id = r.id AND b.name = r.default_branch
                WHERE r.account_id = ?
                ORDER BY r.updated_at DESC
                """, (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("name", rs.getString("name"));
            row.put("jobOpportunityId", rs.getString("job_opportunity_id"));
            row.put("defaultBranch", rs.getString("default_branch"));
            row.put("tipCommitId", rs.getString("tip_commit_id"));
            return row;
        }, accountId);
    }

    @Transactional
    public Map<String, Object> create(String accountId, Map<String, Object> body) {
        String id = Ids.id("rsm_");
        String name = Jsons.str(body, "name");
        if (name.isBlank()) {
            name = "Untitled resume";
        }
        String jobId = emptyToNull(Jsons.str(body, "jobOpportunityId"));
        jdbc.update("""
                INSERT INTO resume_repo (id, account_id, name, job_opportunity_id, default_branch)
                VALUES (?, ?, ?, ?, 'main')
                """, id, accountId, name, jobId);
        jdbc.update("""
                INSERT INTO resume_branch (id, account_id, repo_id, name)
                VALUES (?, ?, ?, 'main')
                """, Ids.id("brn_"), accountId, id);
        Map<String, Object> composed = compose(accountId, body);
        saveDraft(accountId, id, "main", composed, template(body), type(body), length(body));
        audit.record(accountId, "resume.create", id);
        return get(accountId, id);
    }

    public Map<String, Object> get(String accountId, String repoId) {
        Map<String, Object> repo = requireRepo(accountId, repoId);
        repo.put("branches", branches(accountId, repoId));
        repo.put("draft", draft(accountId, repoId));
        repo.put("history", history(accountId, repoId));
        return repo;
    }

    public Map<String, Object> history(String accountId, String repoId) {
        requireRepo(accountId, repoId);
        List<Map<String, Object>> commits = jdbc.query("""
                SELECT id, branch_name, parent_commit_id, message, template_id, resume_type, length_mode,
                       generation_meta::text, created_at
                FROM resume_commit WHERE repo_id = ? AND account_id = ?
                ORDER BY created_at DESC
                """, (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("branchName", rs.getString("branch_name"));
            row.put("parentCommitId", rs.getString("parent_commit_id"));
            row.put("message", rs.getString("message"));
            row.put("templateId", rs.getString("template_id"));
            row.put("resumeType", rs.getString("resume_type"));
            row.put("lengthMode", rs.getString("length_mode"));
            row.put("generationMeta", Jsons.map(mapper, rs.getString("generation_meta")));
            row.put("createdAt", rs.getTimestamp("created_at").toInstant().toString());
            return row;
        }, repoId, accountId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("commits", commits);
        out.put("branches", branches(accountId, repoId));
        return out;
    }

    public Map<String, Object> getCommit(String accountId, String repoId, String commitId) {
        return jdbc.query("""
                SELECT id, repo_id, branch_name, parent_commit_id, message, content_json::text, template_id,
                       resume_type, length_mode, source_record_ids::text, generation_meta::text, created_at
                FROM resume_commit WHERE id = ? AND repo_id = ? AND account_id = ?
                """, rs -> {
            if (!rs.next()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commit not found");
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("repoId", rs.getString("repo_id"));
            row.put("branchName", rs.getString("branch_name"));
            row.put("parentCommitId", rs.getString("parent_commit_id"));
            row.put("message", rs.getString("message"));
            row.put("content", Jsons.map(mapper, rs.getString("content_json")));
            row.put("templateId", rs.getString("template_id"));
            row.put("resumeType", rs.getString("resume_type"));
            row.put("lengthMode", rs.getString("length_mode"));
            row.put("sourceRecordIds", Jsons.map(mapper, "{\"ids\":" + rs.getString("source_record_ids") + "}").get("ids"));
            row.put("generationMeta", Jsons.map(mapper, rs.getString("generation_meta")));
            row.put("createdAt", rs.getTimestamp("created_at").toInstant().toString());
            row.put("immutable", true);
            return row;
        }, commitId, repoId, accountId);
    }

    public Map<String, Object> saveDraft(String accountId, String repoId, Map<String, Object> body) {
        requireRepo(accountId, repoId);
        Map<String, Object> content = body.get("content") instanceof Map<?, ?> m ? cast(m) : compose(accountId, body);
        saveDraft(accountId, repoId, blank(Jsons.str(body, "branchName"), "main"), content, template(body), type(body), length(body));
        return draft(accountId, repoId);
    }

    @Transactional
    public Map<String, Object> commit(String accountId, String repoId, Map<String, Object> body) {
        Map<String, Object> repo = requireRepo(accountId, repoId);
        String branch = blank(Jsons.str(body, "branchName"), String.valueOf(repo.get("defaultBranch")));
        Map<String, Object> draft = draft(accountId, repoId);
        Map<String, Object> content = body.get("content") instanceof Map<?, ?> m ? cast(m) : cast(draft.get("content"));
        String templateId = blank(Jsons.str(body, "templateId"), String.valueOf(draft.get("templateId")));
        String resumeType = blank(Jsons.str(body, "resumeType"), String.valueOf(draft.get("resumeType")));
        String lengthMode = blank(Jsons.str(body, "lengthMode"), String.valueOf(draft.get("lengthMode")));
        String message = blank(Jsons.str(body, "message"), "Save resume");
        String parent = tip(accountId, repoId, branch);
        String commitId = insertCommit(accountId, repoId, branch, parent, message, content, templateId, resumeType, lengthMode,
                body.get("generationMeta") instanceof Map<?, ?> g ? cast(g) : Map.of("source", "manual"));
        jdbc.update("UPDATE resume_branch SET tip_commit_id = ? WHERE repo_id = ? AND name = ? AND account_id = ?",
                commitId, repoId, branch, accountId);
        jdbc.update("UPDATE resume_repo SET updated_at = now() WHERE id = ?", repoId);
        saveDraft(accountId, repoId, branch, content, templateId, resumeType, lengthMode);
        audit.record(accountId, "resume.commit", commitId);
        return getCommit(accountId, repoId, commitId);
    }

    @Transactional
    public Map<String, Object> branch(String accountId, String repoId, Map<String, Object> body) {
        requireRepo(accountId, repoId);
        String name = Jsons.str(body, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Branch name is required");
        }
        String from = Jsons.str(body, "fromCommitId");
        if (from.isBlank()) {
            from = tip(accountId, repoId, blank(Jsons.str(body, "fromBranch"), "main"));
        }
        if (from != null) {
            getCommit(accountId, repoId, from);
        }
        jdbc.update("""
                INSERT INTO resume_branch (id, account_id, repo_id, name, tip_commit_id, created_from_commit_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """, Ids.id("brn_"), accountId, repoId, name, from, from);
        if (from != null) {
            Map<String, Object> commit = getCommit(accountId, repoId, from);
            saveDraft(accountId, repoId, name, cast(commit.get("content")), String.valueOf(commit.get("templateId")),
                    String.valueOf(commit.get("resumeType")), String.valueOf(commit.get("lengthMode")));
        }
        audit.record(accountId, "resume.branch", name);
        return get(accountId, repoId);
    }

    public Map<String, Object> compare(String accountId, String repoId, Map<String, Object> body) {
        Map<String, Object> left = getCommit(accountId, repoId, Jsons.str(body, "leftCommitId"));
        Map<String, Object> right = getCommit(accountId, repoId, Jsons.str(body, "rightCommitId"));
        List<String> leftLines = ResumeRenderer.lines(cast(left.get("content")));
        List<String> rightLines = ResumeRenderer.lines(cast(right.get("content")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("left", left);
        out.put("right", right);
        out.put("leftLines", leftLines);
        out.put("rightLines", rightLines);
        out.put("changed", !leftLines.equals(rightLines)
                || !String.valueOf(left.get("templateId")).equals(String.valueOf(right.get("templateId"))));
        return out;
    }

    @Transactional
    public Map<String, Object> restore(String accountId, String repoId, Map<String, Object> body) {
        String commitId = Jsons.str(body, "commitId");
        Map<String, Object> old = getCommit(accountId, repoId, commitId);
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("content", old.get("content"));
        next.put("templateId", old.get("templateId"));
        next.put("resumeType", old.get("resumeType"));
        next.put("lengthMode", old.get("lengthMode"));
        next.put("branchName", blank(Jsons.str(body, "branchName"), "main"));
        next.put("message", "Restore " + commitId);
        next.put("generationMeta", Map.of("source", "restore", "fromCommitId", commitId));
        return commit(accountId, repoId, next);
    }

    @Transactional
    public Map<String, Object> merge(String accountId, String repoId, Map<String, Object> body) {
        String source = Jsons.str(body, "sourceBranch");
        String target = blank(Jsons.str(body, "targetBranch"), "main");
        String sourceTip = tip(accountId, repoId, source);
        String targetTip = tip(accountId, repoId, target);
        if (sourceTip == null) {
            throw new IllegalArgumentException("Source branch has no commits");
        }
        if (sourceTip.equals(targetTip) || isAncestor(accountId, repoId, targetTip, sourceTip)) {
            jdbc.update("UPDATE resume_branch SET tip_commit_id = ? WHERE repo_id = ? AND name = ? AND account_id = ?",
                    sourceTip, repoId, target, accountId);
            Map<String, Object> commit = getCommit(accountId, repoId, sourceTip);
            saveDraft(accountId, repoId, target, cast(commit.get("content")), String.valueOf(commit.get("templateId")),
                    String.valueOf(commit.get("resumeType")), String.valueOf(commit.get("lengthMode")));
            return Map.of("fastForward", true, "tipCommitId", sourceTip);
        }
        String pick = blank(Jsons.str(body, "take"), "source");
        Map<String, Object> chosen = getCommit(accountId, repoId, "target".equals(pick) ? targetTip : sourceTip);
        Map<String, Object> next = new LinkedHashMap<>();
        next.put("content", body.get("content") instanceof Map<?, ?> m ? cast(m) : chosen.get("content"));
        next.put("templateId", chosen.get("templateId"));
        next.put("resumeType", chosen.get("resumeType"));
        next.put("lengthMode", chosen.get("lengthMode"));
        next.put("branchName", target);
        next.put("message", "Merge " + source + " into " + target);
        next.put("generationMeta", Map.of("source", "merge", "fromBranch", source, "take", pick));
        Map<String, Object> merged = commit(accountId, repoId, next);
        merged.put("fastForward", false);
        return merged;
    }

    public Map<String, Object> validate(String accountId, String repoId, String commitId) {
        Map<String, Object> commit = commitId == null || commitId.isBlank()
                ? Map.of("content", draft(accountId, repoId).get("content"))
                : getCommit(accountId, repoId, commitId);
        List<Map<String, Object>> claims = ClaimValidator.validate(cast(commit.get("content")), allowedIds(accountId));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("claims", claims);
        out.put("unsupported", ClaimValidator.hasUnsupported(claims));
        return out;
    }

    public Map<String, Object> compose(String accountId, Map<String, Object> options) {
        Map<String, Object> profile = profiles.getProfile(accountId);
        Map<String, Object> content = new LinkedHashMap<>();
        Map<String, Object> contact = new LinkedHashMap<>();
        contact.put("fullName", profile.get("fullName"));
        contact.put("email", profile.get("email"));
        contact.put("phone", profile.get("phone"));
        contact.put("location", profile.get("location"));
        contact.put("headline", profile.get("headline"));
        content.put("contact", contact);
        content.put("resumeType", type(options));
        List<Map<String, Object>> sections = new ArrayList<>();
        sections.add(summarySection(profile));
        if ("graduate".equals(type(options)) || "graduate".equals(String.valueOf(profiles.me(accountId).get("persona")))) {
            sections.add(educationSection(profile));
            sections.add(projectSection(profile));
            sections.add(employmentSection(profile));
        } else {
            sections.add(employmentSection(profile));
            sections.add(educationSection(profile));
            sections.add(projectSection(profile));
        }
        sections.add(skillSection(profile));
        content.put("sections", sections);
        return content;
    }

    public Set<String> allowedIds(String accountId) {
        Set<String> ids = new LinkedHashSet<>();
        Map<String, Object> profile = profiles.getProfile(accountId);
        collect(ids, profile.get("id"), "CANDIDATE_ENTERED", false, false);
        for (String key : List.of("summaries", "education", "employment", "skills", "projects", "certifications", "publications", "languages", "awards")) {
            for (Object rowObj : ProfileService.listOf(profile.get(key))) {
                Map<String, Object> row = cast(rowObj);
                collect(ids, row.get("id"), String.valueOf(row.get("provenance")),
                        Boolean.TRUE.equals(row.get("excludedFromDocs")), Boolean.TRUE.equals(row.get("privateFlag")));
                if ("employment".equals(key)) {
                    for (Object line : ProfileService.listOf(row.get("responsibilities"))) {
                        Map<String, Object> item = cast(line);
                        collect(ids, item.get("id"), String.valueOf(item.get("provenance")),
                                Boolean.TRUE.equals(item.get("excludedFromDocs")), false);
                    }
                    for (Object line : ProfileService.listOf(row.get("achievements"))) {
                        Map<String, Object> item = cast(line);
                        collect(ids, item.get("id"), String.valueOf(item.get("provenance")),
                                Boolean.TRUE.equals(item.get("excludedFromDocs")), false);
                    }
                }
            }
        }
        return ids;
    }

    public Map<String, Object> draft(String accountId, String repoId) {
        return jdbc.query("""
                SELECT branch_name, content_json::text, template_id, resume_type, length_mode
                FROM resume_draft WHERE repo_id = ? AND account_id = ?
                """, rs -> {
            Map<String, Object> row = new LinkedHashMap<>();
            if (!rs.next()) {
                row.put("branchName", "main");
                row.put("content", compose(accountId, Map.of()));
                row.put("templateId", "tpl_ats");
                row.put("resumeType", "chronological");
                row.put("lengthMode", "one-page");
                return row;
            }
            row.put("branchName", rs.getString("branch_name"));
            row.put("content", Jsons.map(mapper, rs.getString("content_json")));
            row.put("templateId", rs.getString("template_id"));
            row.put("resumeType", rs.getString("resume_type"));
            row.put("lengthMode", rs.getString("length_mode"));
            return row;
        }, repoId, accountId);
    }

    private void saveDraft(String accountId, String repoId, String branch, Map<String, Object> content,
                           String templateId, String resumeType, String lengthMode) {
        jdbc.update("""
                INSERT INTO resume_draft (repo_id, account_id, branch_name, content_json, template_id, resume_type, length_mode, updated_at)
                VALUES (?, ?, ?, ?::jsonb, ?, ?, ?, now())
                ON CONFLICT (repo_id) DO UPDATE SET branch_name = EXCLUDED.branch_name, content_json = EXCLUDED.content_json,
                    template_id = EXCLUDED.template_id, resume_type = EXCLUDED.resume_type, length_mode = EXCLUDED.length_mode, updated_at = now()
                """, repoId, accountId, branch, Jsons.write(mapper, content), templateId, resumeType, lengthMode);
    }

    private String insertCommit(String accountId, String repoId, String branch, String parent, String message,
                                Map<String, Object> content, String templateId, String resumeType, String lengthMode,
                                Map<String, Object> meta) {
        String id = Ids.id("cmt_");
        jdbc.update("""
                INSERT INTO resume_commit (id, account_id, repo_id, branch_name, parent_commit_id, message, content_json,
                    template_id, resume_type, length_mode, source_record_ids, generation_meta)
                VALUES (?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?, ?, ?::jsonb, ?::jsonb)
                """, id, accountId, repoId, branch, parent, message, Jsons.write(mapper, content), templateId, resumeType, lengthMode,
                Jsons.write(mapper, sourceIds(content)), Jsons.write(mapper, meta));
        return id;
    }

    private List<String> sourceIds(Map<String, Object> content) {
        Set<String> ids = new LinkedHashSet<>();
        for (Object sectionObj : ResumeRenderer.list(content.get("sections"))) {
            for (Object itemObj : ResumeRenderer.list(ResumeRenderer.map(sectionObj).get("items"))) {
                for (Object id : ResumeRenderer.list(ResumeRenderer.map(itemObj).get("sourceRecordIds"))) {
                    ids.add(String.valueOf(id));
                }
            }
        }
        return new ArrayList<>(ids);
    }

    private Map<String, Object> requireRepo(String accountId, String repoId) {
        return jdbc.query("""
                SELECT id, name, job_opportunity_id, default_branch FROM resume_repo WHERE id = ? AND account_id = ?
                """, rs -> {
            if (!rs.next()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found");
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("name", rs.getString("name"));
            row.put("jobOpportunityId", rs.getString("job_opportunity_id"));
            row.put("defaultBranch", rs.getString("default_branch"));
            return row;
        }, repoId, accountId);
    }

    private List<Map<String, Object>> branches(String accountId, String repoId) {
        return jdbc.query("""
                SELECT id, name, tip_commit_id, created_from_commit_id FROM resume_branch
                WHERE repo_id = ? AND account_id = ? ORDER BY name
                """, (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("name", rs.getString("name"));
            row.put("tipCommitId", rs.getString("tip_commit_id"));
            row.put("createdFromCommitId", rs.getString("created_from_commit_id"));
            return row;
        }, repoId, accountId);
    }

    private String tip(String accountId, String repoId, String branch) {
        return jdbc.query("SELECT tip_commit_id FROM resume_branch WHERE repo_id = ? AND name = ? AND account_id = ?",
                rs -> rs.next() ? rs.getString(1) : null, repoId, branch, accountId);
    }

    private boolean isAncestor(String accountId, String repoId, String maybeAncestor, String start) {
        String cursor = start;
        int guard = 0;
        while (cursor != null && guard++ < 500) {
            if (cursor.equals(maybeAncestor)) {
                return true;
            }
            cursor = jdbc.query("SELECT parent_commit_id FROM resume_commit WHERE id = ? AND repo_id = ? AND account_id = ?",
                    rs -> rs.next() ? rs.getString(1) : null, cursor, repoId, accountId);
        }
        return false;
    }

    private Map<String, Object> summarySection(Map<String, Object> profile) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Object rowObj : ProfileService.listOf(profile.get("summaries"))) {
            Map<String, Object> row = cast(rowObj);
            if (!usable(row)) continue;
            items.add(item(String.valueOf(row.get("title")), "", List.of(), String.valueOf(row.get("body")), List.of(row.get("id"))));
        }
        return section("summary", "Summary", items);
    }

    private Map<String, Object> educationSection(Map<String, Object> profile) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Object rowObj : ProfileService.listOf(profile.get("education"))) {
            Map<String, Object> row = cast(rowObj);
            if (!usable(row)) continue;
            items.add(item(row.get("qualification") + " · " + row.get("institution"),
                    dates(row.get("startDate"), row.get("endDate")), List.of(), String.valueOf(row.get("details")), List.of(row.get("id"))));
        }
        return section("education", "Education", items);
    }

    private Map<String, Object> employmentSection(Map<String, Object> profile) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Object rowObj : ProfileService.listOf(profile.get("employment"))) {
            Map<String, Object> row = cast(rowObj);
            if (!usable(row)) continue;
            List<Object> bullets = new ArrayList<>();
            List<Object> sources = new ArrayList<>();
            sources.add(row.get("id"));
            for (Object line : ProfileService.listOf(row.get("achievements"))) {
                Map<String, Object> item = cast(line);
                if (Boolean.TRUE.equals(item.get("excludedFromDocs"))) continue;
                bullets.add(item.get("body"));
                sources.add(item.get("id"));
            }
            for (Object line : ProfileService.listOf(row.get("responsibilities"))) {
                Map<String, Object> item = cast(line);
                if (Boolean.TRUE.equals(item.get("excludedFromDocs"))) continue;
                bullets.add(item.get("body"));
                sources.add(item.get("id"));
            }
            items.add(item(row.get("title") + " · " + row.get("employer"), dates(row.get("startDate"), row.get("endDate")),
                    bullets, "", sources));
        }
        return section("experience", "Experience", items);
    }

    private Map<String, Object> projectSection(Map<String, Object> profile) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Object rowObj : ProfileService.listOf(profile.get("projects"))) {
            Map<String, Object> row = cast(rowObj);
            if (!usable(row) || Boolean.TRUE.equals(row.get("confidential"))) continue;
            items.add(item(String.valueOf(row.get("name")), String.valueOf(row.get("role")),
                    List.of(String.valueOf(row.get("outcomes"))), String.valueOf(row.get("description")), List.of(row.get("id"))));
        }
        return section("projects", "Projects", items);
    }

    private Map<String, Object> skillSection(Map<String, Object> profile) {
        List<Object> names = new ArrayList<>();
        List<Object> sources = new ArrayList<>();
        for (Object rowObj : ProfileService.listOf(profile.get("skills"))) {
            Map<String, Object> row = cast(rowObj);
            if (!usable(row)) continue;
            names.add(row.get("name"));
            sources.add(row.get("id"));
        }
        Map<String, Object> item = item("Skills", "", names, "", sources);
        return section("skills", "Skills", names.isEmpty() ? List.of() : List.of(item));
    }

    private static Map<String, Object> section(String id, String heading, List<Map<String, Object>> items) {
        Map<String, Object> section = new LinkedHashMap<>();
        section.put("id", id);
        section.put("heading", heading);
        section.put("items", items);
        return section;
    }

    private static Map<String, Object> item(Object title, Object subtitle, List<?> bullets, Object text, List<?> sources) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("title", title == null ? "" : String.valueOf(title));
        item.put("subtitle", subtitle == null ? "" : String.valueOf(subtitle));
        item.put("bullets", bullets);
        item.put("text", text == null ? "" : String.valueOf(text));
        item.put("sourceRecordIds", sources);
        item.put("locked", false);
        return item;
    }

    private boolean usable(Map<String, Object> row) {
        return profiles.usableForGeneration(String.valueOf(row.get("provenance")),
                Boolean.TRUE.equals(row.get("excludedFromDocs")), Boolean.TRUE.equals(row.get("privateFlag")));
    }

    private void collect(Set<String> ids, Object id, String provenance, boolean excluded, boolean privateFlag) {
        if (id != null && profiles.usableForGeneration(provenance, excluded, privateFlag)) {
            ids.add(String.valueOf(id));
        }
    }

    private static String dates(Object start, Object end) {
        String a = start == null ? "" : String.valueOf(start);
        String b = end == null ? "" : String.valueOf(end);
        if (a.isBlank() && b.isBlank()) return "";
        return a + " – " + (b.isBlank() ? "Present" : b);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> cast(Object value) {
        return value instanceof Map<?, ?> m ? (Map<String, Object>) m : new LinkedHashMap<>();
    }

    private static String template(Map<String, Object> body) {
        return blank(Jsons.str(body, "templateId"), "tpl_ats");
    }

    private static String type(Map<String, Object> body) {
        return blank(Jsons.str(body, "resumeType"), "chronological");
    }

    private static String length(Map<String, Object> body) {
        return blank(Jsons.str(body, "lengthMode"), "one-page");
    }

    private static String blank(String value, String fallback) {
        return value == null || value.isBlank() || "null".equals(value) ? fallback : value;
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
