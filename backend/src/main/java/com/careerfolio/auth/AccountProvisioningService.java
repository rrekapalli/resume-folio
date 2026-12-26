package com.careerfolio.auth;

import com.careerfolio.Ids;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AccountProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(AccountProvisioningService.class);
    public static final String PROVIDER_GOOGLE = "GOOGLE";
    public static final String PROVIDER_MICROSOFT = "MICROSOFT";

    private final JdbcTemplate jdbc;
    private final AuthProperties authProperties;

    public AccountProvisioningService(JdbcTemplate jdbc, AuthProperties authProperties) {
        this.jdbc = jdbc;
        this.authProperties = authProperties;
    }

    @Transactional
    public CurrentUser upsertFromOidc(OidcUser oidcUser) {
        boolean google = isGoogle(oidcUser);
        String provider = google ? PROVIDER_GOOGLE : PROVIDER_MICROSOFT;
        String subject = google
                ? oidcUser.getSubject()
                : firstNonBlank(oidcUser.getClaimAsString("oid"), oidcUser.getSubject());
        if (subject == null || subject.isBlank()) {
            throw new IllegalStateException(provider + " sign-in did not return a subject");
        }
        if (google && !Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            throw new UnverifiedEmailException("Google account email is not verified");
        }
        String email = google
                ? oidcUser.getEmail()
                : firstNonBlank(oidcUser.getEmail(), oidcUser.getPreferredUsername(), oidcUser.getClaimAsString("upn"));
        if (email == null || email.isBlank()) {
            throw new UnverifiedEmailException(provider + " sign-in did not return an email");
        }
        email = email.trim().toLowerCase(Locale.ROOT);
        String name = firstNonBlank(oidcUser.getFullName(), oidcUser.getName(), email);
        String picture = oidcUser.getPicture();

        String existingAccount = findAccountByIdentity(provider, subject);
        if (existingAccount != null) {
            return touch(existingAccount, email, name, picture);
        }

        String sameEmail = findAccountByEmail(email);
        if (sameEmail != null) {
            linkIdentity(sameEmail, provider, subject, email);
            log.info("Linked {} identity to existing account {}", provider, sameEmail);
            return touch(sameEmail, email, name, picture);
        }

        if (isBootstrapEmail(email) && accountExists(authProperties.getBootstrapAccountId())) {
            String bootstrapId = authProperties.getBootstrapAccountId();
            jdbc.update("""
                    UPDATE account
                    SET email = ?, display_name = ?, picture_url = ?, last_login_at = now(), is_enabled = TRUE
                    WHERE id = ?
                    """, email, name, picture, bootstrapId);
            linkIdentity(bootstrapId, provider, subject, email);
            ensureAccountRows(bootstrapId);
            log.info("Claimed bootstrap account {} for {}", bootstrapId, email);
            return load(bootstrapId);
        }

        String accountId = Ids.id("acct_");
        jdbc.update("""
                INSERT INTO account (id, email, display_name, picture_url, last_login_at, is_enabled)
                VALUES (?, ?, ?, ?, now(), TRUE)
                """, accountId, email, name, picture);
        linkIdentity(accountId, provider, subject, email);
        ensureAccountRows(accountId);
        log.info("Provisioned {} account {} for {}", provider, accountId, email);
        return load(accountId);
    }

    public CurrentUser load(String accountId) {
        return jdbc.query("""
                SELECT id, email, display_name FROM account WHERE id = ? AND is_enabled = TRUE
                """, rs -> {
            if (!rs.next()) {
                throw new IllegalStateException("Account not found or disabled");
            }
            return new CurrentUser(rs.getString("id"), rs.getString("email"), rs.getString("display_name"));
        }, accountId);
    }

    boolean isBootstrapEmail(String email) {
        String bootstrap = authProperties.getBootstrapEmail();
        return bootstrap != null && !bootstrap.isBlank() && bootstrap.trim().equalsIgnoreCase(email);
    }

    private CurrentUser touch(String accountId, String email, String name, String picture) {
        jdbc.update("""
                UPDATE account
                SET email = ?, display_name = ?, picture_url = COALESCE(?, picture_url), last_login_at = now()
                WHERE id = ?
                """, email, name, picture, accountId);
        return load(accountId);
    }

    private void linkIdentity(String accountId, String provider, String subject, String email) {
        jdbc.update("""
                INSERT INTO account_identity (provider, provider_subject, account_id, email)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (provider, provider_subject) DO UPDATE SET email = EXCLUDED.email
                """, provider, subject, accountId, email);
    }

    private String findAccountByIdentity(String provider, String subject) {
        return jdbc.query("""
                SELECT account_id FROM account_identity WHERE provider = ? AND provider_subject = ?
                """, rs -> rs.next() ? rs.getString(1) : null, provider, subject);
    }

    private String findAccountByEmail(String email) {
        return jdbc.query("""
                SELECT id FROM account WHERE lower(email) = ? LIMIT 1
                """, rs -> rs.next() ? rs.getString(1) : null, email);
    }

    private boolean accountExists(String accountId) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM account WHERE id = ?", Integer.class, accountId);
        return count != null && count > 0;
    }

    private void ensureAccountRows(String accountId) {
        jdbc.update("""
                INSERT INTO candidate_profile (id, account_id)
                VALUES (?, ?)
                ON CONFLICT (account_id) DO NOTHING
                """, "prof_" + accountId, accountId);
        jdbc.update("""
                INSERT INTO account_ai_settings (account_id, provider, model, consent_ai)
                VALUES (?, 'ollama', 'llama3.1:8b', FALSE)
                ON CONFLICT (account_id) DO NOTHING
                """, accountId);
        jdbc.update("""
                INSERT INTO preferences (account_id, preferences_json)
                VALUES (?, '{}'::jsonb)
                ON CONFLICT (account_id) DO NOTHING
                """, accountId);
    }

    static boolean isGoogle(OidcUser oidcUser) {
        String issuer = oidcUser.getIssuer() != null ? oidcUser.getIssuer().toString() : "";
        return issuer.contains("accounts.google.com");
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
