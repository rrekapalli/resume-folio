package com.careerfolio.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@Order(0)
public class ProductionAuthGuard implements ApplicationRunner {

    private final AuthProperties authProperties;
    private final Environment environment;

    public ProductionAuthGuard(AuthProperties authProperties, Environment environment) {
        this.authProperties = authProperties;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean prod = Arrays.stream(environment.getActiveProfiles()).anyMatch(p -> p.equalsIgnoreCase("prod"));
        if (prod && !authProperties.isEnabled()) {
            throw new IllegalStateException("careerfolio.auth.enabled=false is not allowed in production");
        }
        if (authProperties.isEnabled()) {
            String key = authProperties.getJwtSigningKey();
            if (key == null || key.isBlank() || key.length() < 32) {
                throw new IllegalStateException("CAREERFOLIO_JWT_SIGNING_KEY must be at least 32 characters when auth is enabled");
            }
        }
    }
}

@Component
@Order(1)
@ConditionalOnProperty(prefix = "careerfolio.auth", name = "enabled", havingValue = "false", matchIfMissing = true)
class DevAccountSeeder implements ApplicationRunner {

    private final AuthProperties authProperties;
    private final JdbcTemplate jdbc;

    DevAccountSeeder(AuthProperties authProperties, JdbcTemplate jdbc) {
        this.authProperties = authProperties;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.update("""
                INSERT INTO account (id, email, display_name)
                VALUES (?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET email = EXCLUDED.email, display_name = EXCLUDED.display_name
                """, authProperties.getDevAccountId(), authProperties.getDevEmail(), authProperties.getDevName());
        jdbc.update("""
                INSERT INTO candidate_profile (id, account_id)
                VALUES (?, ?)
                ON CONFLICT (account_id) DO NOTHING
                """, "prof_" + authProperties.getDevAccountId(), authProperties.getDevAccountId());
        jdbc.update("""
                INSERT INTO account_ai_settings (account_id, provider, model, consent_ai)
                VALUES (?, 'ollama', 'llama3.1:8b', FALSE)
                ON CONFLICT (account_id) DO NOTHING
                """, authProperties.getDevAccountId());
        jdbc.update("""
                INSERT INTO preferences (account_id, preferences_json)
                VALUES (?, '{}'::jsonb)
                ON CONFLICT (account_id) DO NOTHING
                """, authProperties.getDevAccountId());
    }
}
