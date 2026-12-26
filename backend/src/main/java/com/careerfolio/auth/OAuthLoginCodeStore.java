package com.careerfolio.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
public class OAuthLoginCodeStore {

    private static final long TTL_SECONDS = 120;

    public record TokenPair(String accessToken, String refreshToken) {
    }

    private final JdbcTemplate jdbc;

    public OAuthLoginCodeStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String put(String accessToken, String refreshToken) {
        jdbc.update("DELETE FROM auth_login_code WHERE expires_at <= now()");
        String code = UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO auth_login_code (code, access_token, refresh_token, expires_at)
                VALUES (?, ?, ?, ?)
                """, code, accessToken, refreshToken, Timestamp.from(Instant.now().plusSeconds(TTL_SECONDS)));
        return code;
    }

    public Optional<TokenPair> consume(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return jdbc.query("""
                DELETE FROM auth_login_code
                WHERE code = ? AND expires_at > now()
                RETURNING access_token, refresh_token
                """, rs -> {
            if (!rs.next()) {
                return Optional.empty();
            }
            return Optional.of(new TokenPair(rs.getString("access_token"), rs.getString("refresh_token")));
        }, code.trim());
    }
}
