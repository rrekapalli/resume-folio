package com.careerfolio.application;

import com.careerfolio.Ids;
import com.careerfolio.Jsons;
import com.careerfolio.audit.AuditService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ApplicationService {
    private static final Set<String> STATUSES = Set.of(
            "SAVED", "PREPARING", "APPLIED", "INTERVIEW", "OFFER", "REJECTED", "WITHDRAWN");

    private final JdbcTemplate jdbc;
    private final AuditService audit;

    public ApplicationService(JdbcTemplate jdbc, AuditService audit) {
        this.jdbc = jdbc;
        this.audit = audit;
    }

    public List<Map<String, Object>> list(String accountId) {
        return jdbc.query("""
                SELECT a.id, a.job_opportunity_id, a.resume_commit_id, a.letter_version_id, a.status, a.notes, a.follow_up_on,
                       j.title, j.company
                FROM application a
                LEFT JOIN job_opportunity j ON j.id = a.job_opportunity_id
                WHERE a.account_id = ?
                ORDER BY a.updated_at DESC
                """, (rs, i) -> row(rs.getString("id"), rs.getString("job_opportunity_id"), rs.getString("resume_commit_id"),
                rs.getString("letter_version_id"), rs.getString("status"), rs.getString("notes"),
                rs.getDate("follow_up_on"), rs.getString("title"), rs.getString("company")), accountId);
    }

    public Map<String, Object> get(String accountId, String id) {
        Map<String, Object> app = list(accountId).stream().filter(r -> id.equals(r.get("id"))).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        app.put("activities", jdbc.query("""
                SELECT id, kind, body, created_at FROM application_activity WHERE application_id = ? AND account_id = ? ORDER BY created_at
                """, (rs, i) -> Map.of("id", rs.getString("id"), "kind", rs.getString("kind"), "body", rs.getString("body")), id, accountId));
        app.put("answers", jdbc.query("""
                SELECT id, question, answer, word_limit FROM application_answer WHERE application_id = ? AND account_id = ?
                """, (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("question", rs.getString("question"));
            row.put("answer", rs.getString("answer"));
            row.put("wordLimit", rs.getObject("word_limit"));
            return row;
        }, id, accountId));
        return app;
    }

    public Map<String, Object> create(String accountId, Map<String, Object> body) {
        String commitId = Jsons.str(body, "resumeCommitId");
        if (commitId.isBlank()) {
            throw new IllegalArgumentException("Applications bind to a resume commit");
        }
        Integer owned = jdbc.queryForObject("SELECT COUNT(*) FROM resume_commit WHERE id = ? AND account_id = ?",
                Integer.class, commitId, accountId);
        if (owned == null || owned == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commit not found");
        }
        String id = Ids.id("app_");
        jdbc.update("""
                INSERT INTO application (id, account_id, job_opportunity_id, resume_commit_id, letter_version_id, status, notes, follow_up_on)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, id, accountId, empty(Jsons.str(body, "jobOpportunityId")), commitId, empty(Jsons.str(body, "letterVersionId")),
                status(Jsons.str(body, "status"), "SAVED"), Jsons.str(body, "notes"), date(body, "followUpOn"));
        activity(accountId, id, "created", "Application recorded");
        audit.record(accountId, "application.create", id);
        return get(accountId, id);
    }

    public Map<String, Object> update(String accountId, String id, Map<String, Object> body) {
        get(accountId, id);
        String next = Jsons.str(body, "status");
        jdbc.update("""
                UPDATE application SET status = COALESCE(NULLIF(?, ''), status), notes = ?, follow_up_on = ?,
                    resume_commit_id = COALESCE(NULLIF(?, ''), resume_commit_id),
                    letter_version_id = COALESCE(NULLIF(?, ''), letter_version_id),
                    updated_at = now()
                WHERE id = ? AND account_id = ?
                """, next.isBlank() ? "" : status(next, next), Jsons.str(body, "notes"), date(body, "followUpOn"),
                Jsons.str(body, "resumeCommitId"), Jsons.str(body, "letterVersionId"), id, accountId);
        if (!next.isBlank()) {
            activity(accountId, id, "status", next);
        }
        return get(accountId, id);
    }

    public Map<String, Object> addActivity(String accountId, String id, Map<String, Object> body) {
        get(accountId, id);
        activity(accountId, id, Jsons.str(body, "kind").isBlank() ? "note" : Jsons.str(body, "kind"), Jsons.str(body, "body"));
        return get(accountId, id);
    }

    public Map<String, Object> saveAnswer(String accountId, String applicationId, Map<String, Object> body) {
        get(accountId, applicationId);
        String id = Jsons.str(body, "id");
        if (id.isBlank()) {
            id = Ids.id("ans_");
            jdbc.update("""
                    INSERT INTO application_answer (id, account_id, application_id, question, answer, word_limit)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, id, accountId, applicationId, Jsons.str(body, "question"), Jsons.str(body, "answer"),
                    body.get("wordLimit") == null || String.valueOf(body.get("wordLimit")).isBlank()
                            ? null : Integer.parseInt(String.valueOf(body.get("wordLimit"))));
        } else {
            jdbc.update("UPDATE application_answer SET question = ?, answer = ? WHERE id = ? AND account_id = ?",
                    Jsons.str(body, "question"), Jsons.str(body, "answer"), id, accountId);
        }
        return get(accountId, applicationId);
    }

    public Map<String, Object> home(String accountId) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("applications", list(accountId));
        out.put("followUps", list(accountId).stream().filter(a -> a.get("followUpOn") != null).toList());
        return out;
    }

    private void activity(String accountId, String applicationId, String kind, String body) {
        jdbc.update("""
                INSERT INTO application_activity (id, account_id, application_id, kind, body)
                VALUES (?, ?, ?, ?, ?)
                """, Ids.id("act_"), accountId, applicationId, kind, body);
    }

    private static Map<String, Object> row(String id, String jobId, String commitId, String letterId, String status,
                                           String notes, Date follow, String title, String company) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("jobOpportunityId", jobId);
        row.put("resumeCommitId", commitId);
        row.put("letterVersionId", letterId);
        row.put("status", status);
        row.put("notes", notes);
        row.put("followUpOn", follow == null ? null : follow.toLocalDate().toString());
        row.put("jobTitle", title);
        row.put("company", company);
        return row;
    }

    private static String status(String value, String fallback) {
        String next = value == null || value.isBlank() ? fallback : value.toUpperCase();
        if (!STATUSES.contains(next)) {
            throw new IllegalArgumentException("Unknown application status");
        }
        return next;
    }

    private static String empty(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static Date date(Map<String, Object> body, String key) {
        String v = Jsons.str(body, key);
        if (v.isBlank()) return null;
        return Date.valueOf(v.substring(0, 10));
    }
}
