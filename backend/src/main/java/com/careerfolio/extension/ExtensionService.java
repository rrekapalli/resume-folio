package com.careerfolio.extension;

import com.careerfolio.Ids;
import com.careerfolio.Jsons;
import com.careerfolio.profile.ProfileService;
import com.careerfolio.resume.ResumeService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ExtensionService {
    private final JdbcTemplate jdbc;
    private final ProfileService profiles;
    private final ResumeService resumes;

    public ExtensionService(JdbcTemplate jdbc, ProfileService profiles, ResumeService resumes) {
        this.jdbc = jdbc;
        this.profiles = profiles;
        this.resumes = resumes;
    }

    public Map<String, Object> startPairing(String accountId) {
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        jdbc.update("""
                INSERT INTO extension_pairing (code, account_id, expires_at)
                VALUES (?, ?, ?)
                """, code, accountId, Timestamp.from(Instant.now().plusSeconds(600)));
        return Map.of("code", code, "expiresInSeconds", 600);
    }

    public Map<String, Object> completePairing(Map<String, Object> body) {
        String code = Jsons.str(body, "code");
        String accountId = jdbc.query("""
                SELECT account_id FROM extension_pairing
                WHERE code = ? AND consumed_at IS NULL AND expires_at > now()
                """, rs -> rs.next() ? rs.getString(1) : null, code);
        if (accountId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired pairing code");
        }
        jdbc.update("UPDATE extension_pairing SET consumed_at = now() WHERE code = ?", code);
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        String id = Ids.id("ext_");
        jdbc.update("""
                INSERT INTO extension_installation (id, account_id, label, token_hash, expires_at)
                VALUES (?, ?, ?, ?, ?)
                """, id, accountId, Jsons.str(body, "label").isBlank() ? "Chrome" : Jsons.str(body, "label"),
                sha256(token), Timestamp.from(Instant.now().plusSeconds(60 * 60 * 12)));
        return Map.of("installationId", id, "token", token, "expiresInSeconds", 43200);
    }

    public String accountForToken(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing extension token");
        }
        String accountId = jdbc.query("""
                SELECT account_id FROM extension_installation
                WHERE token_hash = ? AND revoked_at IS NULL AND expires_at > now()
                """, rs -> rs.next() ? rs.getString(1) : null, sha256(token));
        if (accountId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Extension token revoked or expired");
        }
        return accountId;
    }

    public List<Map<String, Object>> list(String accountId) {
        return jdbc.query("""
                SELECT id, label, expires_at, revoked_at, created_at FROM extension_installation
                WHERE account_id = ? ORDER BY created_at DESC
                """, (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("label", rs.getString("label"));
            row.put("expiresAt", rs.getTimestamp("expires_at").toInstant().toString());
            row.put("revoked", rs.getTimestamp("revoked_at") != null);
            return row;
        }, accountId);
    }

    public void revoke(String accountId, String id) {
        int n = jdbc.update("UPDATE extension_installation SET revoked_at = now() WHERE id = ? AND account_id = ?", id, accountId);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Installation not found");
    }

    public Map<String, Object> fillPayload(String accountId, String commitId) {
        Map<String, Object> profile = profiles.getProfile(accountId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("fullName", profile.get("fullName"));
        out.put("email", profile.get("email"));
        out.put("phone", profile.get("phone"));
        out.put("location", profile.get("location"));
        out.put("headline", profile.get("headline"));
        if (commitId != null && !commitId.isBlank()) {
            String repoId = jdbc.query("SELECT repo_id FROM resume_commit WHERE id = ? AND account_id = ?",
                    rs -> rs.next() ? rs.getString(1) : null, commitId, accountId);
            if (repoId == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commit not found");
            }
            out.put("resume", resumes.getCommit(accountId, repoId, commitId));
        }
        out.put("neverSubmit", true);
        return out;
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("hash failed");
        }
    }
}
