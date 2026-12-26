package com.careerfolio.account;

import com.careerfolio.audit.AuditService;
import com.careerfolio.profile.ProfileService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AccountService {
    private final JdbcTemplate jdbc;
    private final ProfileService profiles;
    private final AuditService audit;

    public AccountService(JdbcTemplate jdbc, ProfileService profiles, AuditService audit) {
        this.jdbc = jdbc;
        this.profiles = profiles;
        this.audit = audit;
    }

    public Map<String, Object> export(String accountId) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("account", profiles.me(accountId));
        out.put("profile", profiles.getProfile(accountId));
        out.put("jobs", jdbc.queryForList("SELECT id, title, company, status FROM job_opportunity WHERE account_id = ?", accountId));
        out.put("resumes", jdbc.queryForList("SELECT id, name FROM resume_repo WHERE account_id = ?", accountId));
        out.put("applications", jdbc.queryForList("SELECT id, status, resume_commit_id FROM application WHERE account_id = ?", accountId));
        audit.record(accountId, "account.export", "export");
        return out;
    }

    @Transactional
    public void delete(String accountId) {
        audit.record(accountId, "account.delete", "requested");
        jdbc.update("DELETE FROM application_activity WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM application_answer WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM application WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM cover_letter_version WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM resume_draft WHERE account_id = ?", accountId);
        jdbc.update("UPDATE resume_branch SET tip_commit_id = NULL, created_from_commit_id = NULL WHERE account_id = ?", accountId);
        jdbc.update("UPDATE resume_commit SET parent_commit_id = NULL WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM resume_commit WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM resume_branch WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM resume_repo WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM gap_question WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM job_match_detail WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM job_match WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM job_requirement WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM job_opportunity WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM evidence_link WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM evidence_record WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM candidate_document WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM employment_responsibility WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM employment_achievement WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM employment WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM education WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM skill WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM project WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM certification WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM publication WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM language_proficiency WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM achievement WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM professional_summary WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM candidate_link WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM candidate_profile WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM extension_installation WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM extension_pairing WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM ai_generation_run WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM usage_event WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM background_job WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM account_ai_settings WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM preferences WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM auth_refresh_token WHERE account_id = ?", accountId);
        jdbc.update("DELETE FROM account_identity WHERE account_id = ?", accountId);
        jdbc.update("UPDATE account SET is_enabled = FALSE, email = ?, display_name = 'Deleted' WHERE id = ?",
                "deleted+" + accountId + "@invalid.local", accountId);
    }
}
