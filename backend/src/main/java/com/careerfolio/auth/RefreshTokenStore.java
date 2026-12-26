package com.careerfolio.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HexFormat;

@Component
public class RefreshTokenStore {

    private final JdbcTemplate jdbc;

    public RefreshTokenStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void store(String jti, String accountId, String token, Instant expiresAt) {
        jdbc.update("""
                INSERT INTO auth_refresh_token (jti, account_id, token_hash, expires_at)
                VALUES (?, ?, ?, ?)
                """, jti, accountId, sha256(token), Timestamp.from(expiresAt));
    }

    public boolean consume(String jti, String accountId) {
        int updated = jdbc.update("""
                UPDATE auth_refresh_token
                SET revoked_at = now()
                WHERE jti = ? AND account_id = ? AND revoked_at IS NULL AND expires_at > now()
                """, jti, accountId);
        return updated == 1;
    }

    public void revoke(String jti) {
        jdbc.update("UPDATE auth_refresh_token SET revoked_at = now() WHERE jti = ? AND revoked_at IS NULL", jti);
    }

    public void revokeAll(String accountId) {
        jdbc.update("UPDATE auth_refresh_token SET revoked_at = now() WHERE account_id = ? AND revoked_at IS NULL", accountId);
    }

    static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
