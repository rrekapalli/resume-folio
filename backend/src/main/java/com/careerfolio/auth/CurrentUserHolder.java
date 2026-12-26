package com.careerfolio.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequestScope
public class CurrentUserHolder {

    private final CurrentUser user;

    public CurrentUserHolder(HttpServletRequest request, AuthProperties authProperties, JdbcTemplate jdbc) {
        String accountId = (String) request.getAttribute(DevAuthFilter.ACCOUNT_ATTR);
        if (accountId == null || accountId.isBlank()) {
            if (authProperties.isEnabled()) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
            }
            accountId = authProperties.getDevAccountId();
        }
        String finalId = accountId;
        this.user = jdbc.query(
                "SELECT id, email, display_name FROM account WHERE id = ?",
                rs -> {
                    if (!rs.next()) {
                        if (authProperties.isEnabled()) {
                            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
                        }
                        return new CurrentUser(finalId, authProperties.getDevEmail(), authProperties.getDevName());
                    }
                    return new CurrentUser(rs.getString("id"), rs.getString("email"), rs.getString("display_name"));
                },
                accountId);
    }

    public CurrentUser get() {
        return user;
    }
}
