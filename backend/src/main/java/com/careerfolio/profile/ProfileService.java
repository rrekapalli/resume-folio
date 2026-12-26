package com.careerfolio.profile;

import com.careerfolio.Ids;
import com.careerfolio.Jsons;
import com.careerfolio.audit.AuditService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProfileService {
    private static final Set<String> CONFIRMED = Set.of("CANDIDATE_ENTERED", "CANDIDATE_CONFIRMED", "DOCUMENT_SUPPORTED");

    private final JdbcTemplate jdbc;
    private final AuditService audit;

    public ProfileService(JdbcTemplate jdbc, AuditService audit) {
        this.jdbc = jdbc;
        this.audit = audit;
    }

    public Map<String, Object> me(String accountId) {
        return jdbc.query("""
                SELECT id, email, display_name, persona, onboarding_complete, consent_ai
                FROM account WHERE id = ?
                """, rs -> {
            if (!rs.next()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
            }
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("accountId", rs.getString("id"));
            out.put("email", rs.getString("email"));
            out.put("displayName", rs.getString("display_name"));
            out.put("persona", rs.getString("persona"));
            out.put("onboardingComplete", rs.getBoolean("onboarding_complete"));
            out.put("consentAi", rs.getBoolean("consent_ai"));
            return out;
        }, accountId);
    }

    public Map<String, Object> onboard(String accountId, Map<String, Object> body) {
        String persona = Jsons.str(body, "persona");
        if (!Set.of("graduate", "experienced", "executive").contains(persona)) {
            throw new IllegalArgumentException("Choose a persona: graduate, experienced, or executive");
        }
        jdbc.update("UPDATE account SET persona = ?, onboarding_complete = TRUE WHERE id = ?", persona, accountId);
        audit.record(accountId, "onboarding", persona);
        return me(accountId);
    }

    public Map<String, Object> getProfile(String accountId) {
        ensureProfile(accountId);
        Map<String, Object> profile = jdbc.query("""
                SELECT id, full_name, headline, location, phone, email FROM candidate_profile WHERE account_id = ?
                """, rs -> {
            rs.next();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("fullName", rs.getString("full_name"));
            row.put("headline", rs.getString("headline"));
            row.put("location", rs.getString("location"));
            row.put("phone", rs.getString("phone"));
            row.put("email", rs.getString("email"));
            return row;
        }, accountId);
        profile.put("links", list(accountId, "links"));
        profile.put("summaries", list(accountId, "summaries"));
        profile.put("education", list(accountId, "education"));
        profile.put("employment", listEmployment(accountId));
        profile.put("skills", list(accountId, "skills"));
        profile.put("projects", list(accountId, "projects"));
        profile.put("certifications", list(accountId, "certifications"));
        profile.put("publications", list(accountId, "publications"));
        profile.put("languages", list(accountId, "languages"));
        profile.put("awards", list(accountId, "awards"));
        return profile;
    }

    public Map<String, Object> putProfile(String accountId, Map<String, Object> body) {
        ensureProfile(accountId);
        jdbc.update("""
                UPDATE candidate_profile
                SET full_name = ?, headline = ?, location = ?, phone = ?, email = ?, updated_at = now()
                WHERE account_id = ?
                """, Jsons.str(body, "fullName"), Jsons.str(body, "headline"), Jsons.str(body, "location"),
                Jsons.str(body, "phone"), Jsons.str(body, "email"), accountId);
        return getProfile(accountId);
    }

    public Map<String, Object> completeness(String accountId) {
        Map<String, Object> me = me(accountId);
        String persona = me.get("persona") == null ? "experienced" : String.valueOf(me.get("persona"));
        Map<String, Object> profile = getProfile(accountId);
        List<String> missing = new ArrayList<>();
        if (blank(profile.get("fullName"))) missing.add("Full name");
        if (blank(profile.get("email"))) missing.add("Email");
        if (blank(profile.get("headline"))) missing.add("Headline");
        if (listOf(profile.get("education")).isEmpty()) missing.add("Education");
        if ("graduate".equals(persona)) {
            if (listOf(profile.get("projects")).isEmpty()) missing.add("At least one project");
        } else if (listOf(profile.get("employment")).isEmpty()) {
            missing.add("Employment");
        }
        if (listOf(profile.get("skills")).isEmpty()) missing.add("Skills");
        if ("executive".equals(persona)) {
            boolean scope = listOf(profile.get("employment")).stream()
                    .anyMatch(row -> !blank(((Map<?, ?>) row).get("leadershipScope")));
            if (!scope) missing.add("Leadership scope on an employment record");
        }
        int total = "executive".equals(persona) ? 7 : 6;
        int done = Math.max(0, total - missing.size());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("persona", persona);
        out.put("percent", Math.round(done * 100.0 / total));
        out.put("missing", missing);
        return out;
    }

    public List<Map<String, Object>> list(String accountId, String collection) {
        return switch (collection) {
            case "links" -> jdbc.query("SELECT * FROM candidate_link WHERE account_id = ? ORDER BY created_at", this::linkRow, accountId);
            case "summaries" -> jdbc.query("SELECT * FROM professional_summary WHERE account_id = ? ORDER BY created_at", this::summaryRow, accountId);
            case "education" -> jdbc.query("SELECT * FROM education WHERE account_id = ? ORDER BY start_date NULLS LAST", this::educationRow, accountId);
            case "skills" -> jdbc.query("SELECT * FROM skill WHERE account_id = ? ORDER BY name", this::skillRow, accountId);
            case "projects" -> jdbc.query("SELECT * FROM project WHERE account_id = ? ORDER BY start_date NULLS LAST", this::projectRow, accountId);
            case "certifications" -> jdbc.query("SELECT * FROM certification WHERE account_id = ? ORDER BY issued_on NULLS LAST", this::certRow, accountId);
            case "publications" -> jdbc.query("SELECT * FROM publication WHERE account_id = ? ORDER BY published_on NULLS LAST", this::pubRow, accountId);
            case "languages" -> jdbc.query("SELECT * FROM language_proficiency WHERE account_id = ? ORDER BY language", this::langRow, accountId);
            case "awards" -> jdbc.query("SELECT * FROM achievement WHERE account_id = ? ORDER BY awarded_on NULLS LAST", this::awardRow, accountId);
            case "employment" -> listEmployment(accountId);
            default -> throw new IllegalArgumentException("Unknown profile collection");
        };
    }

    public Map<String, Object> create(String accountId, String collection, Map<String, Object> body) {
        String id = Ids.id(prefix(collection));
        String provenance = provenance(body, "CANDIDATE_ENTERED");
        switch (collection) {
            case "links" -> jdbc.update("""
                    INSERT INTO candidate_link (id, account_id, label, url, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "label"), Jsons.str(body, "url"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "summaries" -> jdbc.update("""
                    INSERT INTO professional_summary (id, account_id, title, body, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "title"), Jsons.str(body, "body"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "education" -> jdbc.update("""
                    INSERT INTO education (id, account_id, institution, qualification, field, start_date, end_date, details, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "institution"), Jsons.str(body, "qualification"), Jsons.str(body, "field"),
                    date(body, "startDate"), date(body, "endDate"), Jsons.str(body, "details"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "employment" -> {
                jdbc.update("""
                        INSERT INTO employment (id, account_id, employer, title, employment_type, location, work_arrangement,
                            start_date, end_date, current_flag, department, leadership_scope, team_size, reason_for_leaving,
                            provenance, private_flag, excluded_from_docs)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """, id, accountId, Jsons.str(body, "employer"), Jsons.str(body, "title"), Jsons.str(body, "employmentType"),
                        Jsons.str(body, "location"), Jsons.str(body, "workArrangement"), date(body, "startDate"), date(body, "endDate"),
                        Jsons.bool(body, "currentFlag"), Jsons.str(body, "department"), Jsons.str(body, "leadershipScope"),
                        intOrNull(body, "teamSize"), Jsons.str(body, "reasonForLeaving"), provenance,
                        Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
                replaceEmploymentLines(accountId, id, body);
            }
            case "skills" -> jdbc.update("""
                    INSERT INTO skill (id, account_id, name, category, proficiency, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "name"), blankTo(Jsons.str(body, "category"), "technical"),
                    Jsons.str(body, "proficiency"), provenance, Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "projects" -> jdbc.update("""
                    INSERT INTO project (id, account_id, name, description, organization, role, start_date, end_date, problem, actions, outcomes,
                        confidential, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "name"), Jsons.str(body, "description"), Jsons.str(body, "organization"),
                    Jsons.str(body, "role"), date(body, "startDate"), date(body, "endDate"), Jsons.str(body, "problem"),
                    Jsons.str(body, "actions"), Jsons.str(body, "outcomes"), Jsons.bool(body, "confidential"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "certifications" -> jdbc.update("""
                    INSERT INTO certification (id, account_id, name, issuer, issued_on, expires_on, credential_id, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "name"), Jsons.str(body, "issuer"), date(body, "issuedOn"), date(body, "expiresOn"),
                    Jsons.str(body, "credentialId"), provenance, Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "publications" -> jdbc.update("""
                    INSERT INTO publication (id, account_id, title, venue, published_on, url, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "title"), Jsons.str(body, "venue"), date(body, "publishedOn"), Jsons.str(body, "url"),
                    provenance, Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "languages" -> jdbc.update("""
                    INSERT INTO language_proficiency (id, account_id, language, proficiency, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "language"), Jsons.str(body, "proficiency"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            case "awards" -> jdbc.update("""
                    INSERT INTO achievement (id, account_id, title, body, awarded_on, provenance, private_flag, excluded_from_docs)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, id, accountId, Jsons.str(body, "title"), Jsons.str(body, "body"), date(body, "awardedOn"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"));
            default -> throw new IllegalArgumentException("Unknown profile collection");
        }
        return getOwned(accountId, collection, id);
    }

    public Map<String, Object> update(String accountId, String collection, String id, Map<String, Object> body) {
        requireOwned(accountId, table(collection), id);
        String provenance = provenance(body, null);
        switch (collection) {
            case "links" -> jdbc.update("""
                    UPDATE candidate_link SET label=?, url=?, provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "label"), Jsons.str(body, "url"), provenance, Jsons.bool(body, "privateFlag"),
                    Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "summaries" -> jdbc.update("""
                    UPDATE professional_summary SET title=?, body=?, provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "title"), Jsons.str(body, "body"), provenance, Jsons.bool(body, "privateFlag"),
                    Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "education" -> jdbc.update("""
                    UPDATE education SET institution=?, qualification=?, field=?, start_date=?, end_date=?, details=?,
                        provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "institution"), Jsons.str(body, "qualification"), Jsons.str(body, "field"),
                    date(body, "startDate"), date(body, "endDate"), Jsons.str(body, "details"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "employment" -> {
                jdbc.update("""
                        UPDATE employment SET employer=?, title=?, employment_type=?, location=?, work_arrangement=?, start_date=?, end_date=?,
                            current_flag=?, department=?, leadership_scope=?, team_size=?, reason_for_leaving=?,
                            provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                        WHERE id=? AND account_id=?
                        """, Jsons.str(body, "employer"), Jsons.str(body, "title"), Jsons.str(body, "employmentType"),
                        Jsons.str(body, "location"), Jsons.str(body, "workArrangement"), date(body, "startDate"), date(body, "endDate"),
                        Jsons.bool(body, "currentFlag"), Jsons.str(body, "department"), Jsons.str(body, "leadershipScope"),
                        intOrNull(body, "teamSize"), Jsons.str(body, "reasonForLeaving"), provenance,
                        Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
                replaceEmploymentLines(accountId, id, body);
            }
            case "skills" -> jdbc.update("""
                    UPDATE skill SET name=?, category=?, proficiency=?, provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "name"), blankTo(Jsons.str(body, "category"), "technical"), Jsons.str(body, "proficiency"),
                    provenance, Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "projects" -> jdbc.update("""
                    UPDATE project SET name=?, description=?, organization=?, role=?, start_date=?, end_date=?, problem=?, actions=?, outcomes=?,
                        confidential=?, provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "name"), Jsons.str(body, "description"), Jsons.str(body, "organization"), Jsons.str(body, "role"),
                    date(body, "startDate"), date(body, "endDate"), Jsons.str(body, "problem"), Jsons.str(body, "actions"),
                    Jsons.str(body, "outcomes"), Jsons.bool(body, "confidential"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "certifications" -> jdbc.update("""
                    UPDATE certification SET name=?, issuer=?, issued_on=?, expires_on=?, credential_id=?,
                        provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "name"), Jsons.str(body, "issuer"), date(body, "issuedOn"), date(body, "expiresOn"),
                    Jsons.str(body, "credentialId"), provenance, Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "publications" -> jdbc.update("""
                    UPDATE publication SET title=?, venue=?, published_on=?, url=?, provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "title"), Jsons.str(body, "venue"), date(body, "publishedOn"), Jsons.str(body, "url"),
                    provenance, Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "languages" -> jdbc.update("""
                    UPDATE language_proficiency SET language=?, proficiency=?, provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "language"), Jsons.str(body, "proficiency"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
            case "awards" -> jdbc.update("""
                    UPDATE achievement SET title=?, body=?, awarded_on=?, provenance=COALESCE(?, provenance), private_flag=?, excluded_from_docs=?, updated_at=now()
                    WHERE id=? AND account_id=?
                    """, Jsons.str(body, "title"), Jsons.str(body, "body"), date(body, "awardedOn"), provenance,
                    Jsons.bool(body, "privateFlag"), Jsons.bool(body, "excludedFromDocs"), id, accountId);
            default -> throw new IllegalArgumentException("Unknown profile collection");
        }
        return getOwned(accountId, collection, id);
    }

    public void delete(String accountId, String collection, String id) {
        requireOwned(accountId, table(collection), id);
        jdbc.update("DELETE FROM " + table(collection) + " WHERE id = ? AND account_id = ?", id, accountId);
    }

    public Map<String, Object> confirm(String accountId, String collection, String id) {
        requireOwned(accountId, table(collection), id);
        jdbc.update("UPDATE " + table(collection) + " SET provenance = 'CANDIDATE_CONFIRMED', updated_at = now() WHERE id = ? AND account_id = ?",
                id, accountId);
        return getOwned(accountId, collection, id);
    }

    public boolean usableForGeneration(String provenance, boolean excluded, boolean privateFlag) {
        return CONFIRMED.contains(provenance) && !excluded && !privateFlag;
    }

    public List<Map<String, Object>> listEmployment(String accountId) {
        List<Map<String, Object>> rows = jdbc.query(
                "SELECT * FROM employment WHERE account_id = ? ORDER BY start_date DESC NULLS LAST", this::employmentRow, accountId);
        for (Map<String, Object> row : rows) {
            String id = String.valueOf(row.get("id"));
            row.put("responsibilities", jdbc.query(
                    "SELECT id, body, sort_order, provenance, excluded_from_docs FROM employment_responsibility WHERE employment_id = ? ORDER BY sort_order",
                    (rs, i) -> {
                        Map<String, Object> line = new LinkedHashMap<>();
                        line.put("id", rs.getString("id"));
                        line.put("body", rs.getString("body"));
                        line.put("sortOrder", rs.getInt("sort_order"));
                        line.put("provenance", rs.getString("provenance"));
                        line.put("excludedFromDocs", rs.getBoolean("excluded_from_docs"));
                        return line;
                    }, id));
            row.put("achievements", jdbc.query(
                    "SELECT id, body, metric, sort_order, provenance, excluded_from_docs FROM employment_achievement WHERE employment_id = ? ORDER BY sort_order",
                    (rs, i) -> {
                        Map<String, Object> line = new LinkedHashMap<>();
                        line.put("id", rs.getString("id"));
                        line.put("body", rs.getString("body"));
                        line.put("metric", rs.getString("metric"));
                        line.put("sortOrder", rs.getInt("sort_order"));
                        line.put("provenance", rs.getString("provenance"));
                        line.put("excludedFromDocs", rs.getBoolean("excluded_from_docs"));
                        return line;
                    }, id));
        }
        return rows;
    }

    private void replaceEmploymentLines(String accountId, String employmentId, Map<String, Object> body) {
        jdbc.update("DELETE FROM employment_responsibility WHERE employment_id = ?", employmentId);
        jdbc.update("DELETE FROM employment_achievement WHERE employment_id = ?", employmentId);
        int i = 0;
        for (Object item : listOf(body.get("responsibilities"))) {
            String text = item instanceof Map<?, ?> m ? String.valueOf(m.get("body") == null ? "" : m.get("body")) : String.valueOf(item);
            if (text.isBlank()) continue;
            jdbc.update("""
                    INSERT INTO employment_responsibility (id, account_id, employment_id, body, sort_order)
                    VALUES (?, ?, ?, ?, ?)
                    """, Ids.id("rsp_"), accountId, employmentId, text, i++);
        }
        i = 0;
        for (Object item : listOf(body.get("achievements"))) {
            String text;
            String metric = "";
            if (item instanceof Map<?, ?> m) {
                text = String.valueOf(m.get("body") == null ? "" : m.get("body"));
                metric = String.valueOf(m.get("metric") == null ? "" : m.get("metric"));
            } else {
                text = String.valueOf(item);
            }
            if (text.isBlank()) continue;
            jdbc.update("""
                    INSERT INTO employment_achievement (id, account_id, employment_id, body, metric, sort_order)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, Ids.id("ach_"), accountId, employmentId, text, metric, i++);
        }
    }

    private Map<String, Object> getOwned(String accountId, String collection, String id) {
        return list(accountId, collection).stream()
                .filter(row -> id.equals(row.get("id")))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found"));
    }

    private void requireOwned(String accountId, String table, String id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE id = ? AND account_id = ?", Integer.class, id, accountId);
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found");
        }
    }

    private void ensureProfile(String accountId) {
        jdbc.update("""
                INSERT INTO candidate_profile (id, account_id) VALUES (?, ?)
                ON CONFLICT (account_id) DO NOTHING
                """, "prof_" + accountId, accountId);
    }

    private static String table(String collection) {
        return switch (collection) {
            case "links" -> "candidate_link";
            case "summaries" -> "professional_summary";
            case "education" -> "education";
            case "employment" -> "employment";
            case "skills" -> "skill";
            case "projects" -> "project";
            case "certifications" -> "certification";
            case "publications" -> "publication";
            case "languages" -> "language_proficiency";
            case "awards" -> "achievement";
            default -> throw new IllegalArgumentException("Unknown profile collection");
        };
    }

    private static String prefix(String collection) {
        return switch (collection) {
            case "links" -> "lnk_";
            case "summaries" -> "sum_";
            case "education" -> "edu_";
            case "employment" -> "emp_";
            case "skills" -> "skl_";
            case "projects" -> "prj_";
            case "certifications" -> "crt_";
            case "publications" -> "pub_";
            case "languages" -> "lng_";
            case "awards" -> "awd_";
            default -> "rec_";
        };
    }

    private static String provenance(Map<String, Object> body, String fallback) {
        String value = Jsons.str(body, "provenance");
        if (value.isBlank()) {
            return fallback;
        }
        return value;
    }

    private Map<String, Object> flags(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getString("id"));
        row.put("provenance", rs.getString("provenance"));
        row.put("privateFlag", rs.getBoolean("private_flag"));
        row.put("excludedFromDocs", rs.getBoolean("excluded_from_docs"));
        return row;
    }

    private Map<String, Object> linkRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("label", rs.getString("label"));
        row.put("url", rs.getString("url"));
        return row;
    }

    private Map<String, Object> summaryRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("title", rs.getString("title"));
        row.put("body", rs.getString("body"));
        return row;
    }

    private Map<String, Object> educationRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("institution", rs.getString("institution"));
        row.put("qualification", rs.getString("qualification"));
        row.put("field", rs.getString("field"));
        row.put("startDate", dateStr(rs, "start_date"));
        row.put("endDate", dateStr(rs, "end_date"));
        row.put("details", rs.getString("details"));
        return row;
    }

    private Map<String, Object> employmentRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("employer", rs.getString("employer"));
        row.put("title", rs.getString("title"));
        row.put("employmentType", rs.getString("employment_type"));
        row.put("location", rs.getString("location"));
        row.put("workArrangement", rs.getString("work_arrangement"));
        row.put("startDate", dateStr(rs, "start_date"));
        row.put("endDate", dateStr(rs, "end_date"));
        row.put("currentFlag", rs.getBoolean("current_flag"));
        row.put("department", rs.getString("department"));
        row.put("leadershipScope", rs.getString("leadership_scope"));
        row.put("teamSize", rs.getObject("team_size"));
        row.put("reasonForLeaving", rs.getString("reason_for_leaving"));
        return row;
    }

    private Map<String, Object> skillRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("name", rs.getString("name"));
        row.put("category", rs.getString("category"));
        row.put("proficiency", rs.getString("proficiency"));
        return row;
    }

    private Map<String, Object> projectRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("name", rs.getString("name"));
        row.put("description", rs.getString("description"));
        row.put("organization", rs.getString("organization"));
        row.put("role", rs.getString("role"));
        row.put("startDate", dateStr(rs, "start_date"));
        row.put("endDate", dateStr(rs, "end_date"));
        row.put("problem", rs.getString("problem"));
        row.put("actions", rs.getString("actions"));
        row.put("outcomes", rs.getString("outcomes"));
        row.put("confidential", rs.getBoolean("confidential"));
        return row;
    }

    private Map<String, Object> certRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("name", rs.getString("name"));
        row.put("issuer", rs.getString("issuer"));
        row.put("issuedOn", dateStr(rs, "issued_on"));
        row.put("expiresOn", dateStr(rs, "expires_on"));
        row.put("credentialId", rs.getString("credential_id"));
        return row;
    }

    private Map<String, Object> pubRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("title", rs.getString("title"));
        row.put("venue", rs.getString("venue"));
        row.put("publishedOn", dateStr(rs, "published_on"));
        row.put("url", rs.getString("url"));
        return row;
    }

    private Map<String, Object> langRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("language", rs.getString("language"));
        row.put("proficiency", rs.getString("proficiency"));
        return row;
    }

    private Map<String, Object> awardRow(ResultSet rs, int i) throws SQLException {
        Map<String, Object> row = flags(rs);
        row.put("title", rs.getString("title"));
        row.put("body", rs.getString("body"));
        row.put("awardedOn", dateStr(rs, "awarded_on"));
        return row;
    }

    private static String dateStr(ResultSet rs, String col) throws SQLException {
        Date d = rs.getDate(col);
        return d == null ? null : d.toLocalDate().toString();
    }

    private static Date date(Map<String, Object> body, String key) {
        String v = Jsons.str(body, key);
        if (v.isBlank() || "null".equals(v)) {
            return null;
        }
        return Date.valueOf(v.length() >= 10 ? v.substring(0, 10) : v);
    }

    private static Integer intOrNull(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (v == null || String.valueOf(v).isBlank()) {
            return null;
        }
        return Integer.parseInt(String.valueOf(v));
    }

    @SuppressWarnings("unchecked")
    public static List<Object> listOf(Object value) {
        if (value instanceof List<?> list) {
            return (List<Object>) list;
        }
        return List.of();
    }

    private static boolean blank(Object value) {
        return value == null || String.valueOf(value).isBlank();
    }

    private static String blankTo(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
