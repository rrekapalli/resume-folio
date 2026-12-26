package com.careerfolio.audit;

import com.careerfolio.Ids;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final JdbcTemplate jdbc;

    public AuditService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void record(String accountId, String kind, String detail) {
        jdbc.update("""
                INSERT INTO audit_event (id, account_id, kind, detail)
                VALUES (?, ?, ?, ?)
                """, Ids.id("aud_"), accountId, kind, detail == null ? "" : detail);
    }
}
