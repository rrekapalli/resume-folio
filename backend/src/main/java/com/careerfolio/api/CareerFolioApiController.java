package com.careerfolio.api;

import com.careerfolio.account.AccountService;
import com.careerfolio.ai.AiGateway;
import com.careerfolio.application.ApplicationService;
import com.careerfolio.auth.CurrentUserHolder;
import com.careerfolio.auth.PreferencesService;
import com.careerfolio.evidence.EvidenceService;
import com.careerfolio.extension.ExtensionService;
import com.careerfolio.job.JobService;
import com.careerfolio.letter.LetterService;
import com.careerfolio.profile.ProfileService;
import com.careerfolio.resume.ClaimValidator;
import com.careerfolio.resume.ResumeRenderer;
import com.careerfolio.resume.ResumeService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1")
public class CareerFolioApiController {
    private final CurrentUserHolder currentUser;
    private final PreferencesService preferences;
    private final ProfileService profiles;
    private final EvidenceService evidence;
    private final ResumeService resumes;
    private final JobService jobs;
    private final LetterService letters;
    private final ApplicationService applications;
    private final AccountService accounts;
    private final AiGateway ai;
    private final ExtensionService extensions;

    public CareerFolioApiController(CurrentUserHolder currentUser, PreferencesService preferences, ProfileService profiles,
                                    EvidenceService evidence, ResumeService resumes, JobService jobs, LetterService letters,
                                    ApplicationService applications, AccountService accounts, AiGateway ai,
                                    ExtensionService extensions) {
        this.currentUser = currentUser;
        this.preferences = preferences;
        this.profiles = profiles;
        this.evidence = evidence;
        this.resumes = resumes;
        this.jobs = jobs;
        this.letters = letters;
        this.applications = applications;
        this.accounts = accounts;
        this.ai = ai;
        this.extensions = extensions;
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        return profiles.me(account());
    }

    @PostMapping("/me/onboarding")
    public Map<String, Object> onboard(@RequestBody Map<String, Object> body) {
        return profiles.onboard(account(), body);
    }

    @GetMapping("/me/preferences")
    public Map<String, Object> getPreferences() {
        return preferences.get(account());
    }

    @PutMapping("/me/preferences")
    public Map<String, Object> putPreferences(@RequestBody Map<String, Object> body) {
        return preferences.put(account(), body);
    }

    @GetMapping("/me/export")
    public Map<String, Object> exportAccount() {
        return accounts.export(account());
    }

    @DeleteMapping("/me")
    public Map<String, Object> deleteAccount() {
        accounts.delete(account());
        return Map.of("deleted", true);
    }

    @GetMapping("/ai/settings")
    public Map<String, Object> aiSettings() {
        return ai.settings(account());
    }

    @PutMapping("/ai/settings")
    public Map<String, Object> saveAiSettings(@RequestBody Map<String, Object> body) {
        return ai.saveSettings(account(), body);
    }

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return profiles.getProfile(account());
    }

    @PutMapping("/profile")
    public Map<String, Object> putProfile(@RequestBody Map<String, Object> body) {
        return profiles.putProfile(account(), body);
    }

    @GetMapping("/profile/completeness")
    public Map<String, Object> completeness() {
        return profiles.completeness(account());
    }

    @GetMapping("/profile/{collection}")
    public List<Map<String, Object>> listCollection(@PathVariable String collection) {
        return profiles.list(account(), collection);
    }

    @PostMapping("/profile/{collection}")
    public Map<String, Object> createCollection(@PathVariable String collection, @RequestBody Map<String, Object> body) {
        return profiles.create(account(), collection, body);
    }

    @PutMapping("/profile/{collection}/{id}")
    public Map<String, Object> updateCollection(@PathVariable String collection, @PathVariable String id,
                                                @RequestBody Map<String, Object> body) {
        return profiles.update(account(), collection, id, body);
    }

    @DeleteMapping("/profile/{collection}/{id}")
    public Map<String, Object> deleteCollection(@PathVariable String collection, @PathVariable String id) {
        profiles.delete(account(), collection, id);
        return Map.of("deleted", true);
    }

    @PostMapping("/profile/{collection}/{id}/confirm")
    public Map<String, Object> confirmCollection(@PathVariable String collection, @PathVariable String id) {
        return profiles.confirm(account(), collection, id);
    }

    @PostMapping("/profile/import")
    public Map<String, Object> importResume(@RequestParam("file") MultipartFile file) throws Exception {
        return jobs.importResume(account(), file);
    }

    @PostMapping("/profile/import/{jobId}/confirm")
    public Map<String, Object> confirmImport(@PathVariable String jobId, @RequestBody Map<String, Object> body) {
        return jobs.confirmImport(account(), jobId, body);
    }

    @GetMapping("/evidence")
    public List<Map<String, Object>> evidence() {
        return evidence.listEvidence(account());
    }

    @PostMapping("/evidence")
    public Map<String, Object> createEvidence(@RequestBody Map<String, Object> body) {
        return evidence.createEvidence(account(), body);
    }

    @GetMapping("/evidence/{id}")
    public Map<String, Object> getEvidence(@PathVariable String id) {
        return evidence.getEvidence(account(), id);
    }

    @DeleteMapping("/evidence/{id}")
    public Map<String, Object> deleteEvidence(@PathVariable String id) {
        evidence.deleteEvidence(account(), id);
        return Map.of("deleted", true);
    }

    @GetMapping("/documents")
    public List<Map<String, Object>> documents() {
        return evidence.listDocuments(account());
    }

    @PostMapping("/documents")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) throws Exception {
        return evidence.upload(account(), file);
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<Resource> download(@PathVariable String id) {
        Map<String, Object> meta = evidence.documentMeta(account(), id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(String.valueOf(meta.get("filename")), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(String.valueOf(meta.get("contentType"))))
                .body(evidence.download(account(), id));
    }

    @DeleteMapping("/documents/{id}")
    public Map<String, Object> deleteDocument(@PathVariable String id) throws Exception {
        evidence.deleteDocument(account(), id);
        return Map.of("deleted", true);
    }

    @GetMapping("/resume-templates")
    public List<Map<String, Object>> templates() {
        return resumes.templates();
    }

    @GetMapping("/resumes")
    public List<Map<String, Object>> resumes() {
        return resumes.list(account());
    }

    @PostMapping("/resumes")
    public Map<String, Object> createResume(@RequestBody Map<String, Object> body) {
        return resumes.create(account(), body);
    }

    @PostMapping("/jobs/{jobId}/resumes")
    public Map<String, Object> createJobResume(@PathVariable String jobId, @RequestBody Map<String, Object> body) {
        body.put("jobOpportunityId", jobId);
        return resumes.create(account(), body);
    }

    @GetMapping("/resumes/{id}")
    public Map<String, Object> resume(@PathVariable String id) {
        return resumes.get(account(), id);
    }

    @PutMapping("/resumes/{id}")
    public Map<String, Object> saveDraft(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return resumes.saveDraft(account(), id, body);
    }

    @GetMapping("/resumes/{id}/history")
    public Map<String, Object> history(@PathVariable String id) {
        return resumes.history(account(), id);
    }

    @PostMapping("/resumes/{id}/commits")
    public Map<String, Object> commit(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return resumes.commit(account(), id, body);
    }

    @GetMapping("/resumes/{id}/commits/{commitId}")
    public Map<String, Object> commit(@PathVariable String id, @PathVariable String commitId) {
        return resumes.getCommit(account(), id, commitId);
    }

    @PostMapping("/resumes/{id}/branches")
    public Map<String, Object> branch(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return resumes.branch(account(), id, body);
    }

    @PostMapping("/resumes/{id}/compare")
    public Map<String, Object> compare(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return resumes.compare(account(), id, body);
    }

    @PostMapping("/resumes/{id}/restore")
    public Map<String, Object> restore(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return resumes.restore(account(), id, body);
    }

    @PostMapping("/resumes/{id}/merge")
    public Map<String, Object> merge(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return resumes.merge(account(), id, body);
    }

    @PostMapping("/resumes/{id}/validate")
    public Map<String, Object> validate(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        String commitId = body == null ? "" : String.valueOf(body.getOrDefault("commitId", ""));
        return resumes.validate(account(), id, commitId);
    }

    @GetMapping("/resumes/{id}/preview")
    public Map<String, Object> preview(@PathVariable String id, @RequestParam(required = false) String commitId) {
        Map<String, Object> content;
        String templateId;
        if (commitId != null && !commitId.isBlank()) {
            Map<String, Object> commit = resumes.getCommit(account(), id, commitId);
            content = ResumeService.cast(commit.get("content"));
            templateId = String.valueOf(commit.get("templateId"));
        } else {
            Map<String, Object> draft = resumes.draft(account(), id);
            content = ResumeService.cast(draft.get("content"));
            templateId = String.valueOf(draft.get("templateId"));
        }
        return Map.of("html", ResumeRenderer.html(content, templateId), "lines", ResumeRenderer.lines(content));
    }

    @PostMapping("/resumes/{id}/render")
    public Map<String, Object> render(@PathVariable String id, @RequestBody Map<String, Object> body) throws Exception {
        String commitId = String.valueOf(body.getOrDefault("commitId", ""));
        if (commitId.isBlank()) {
            throw new IllegalArgumentException("Export requires a commit id");
        }
        Map<String, Object> validation = resumes.validate(account(), id, commitId);
        if (Boolean.TRUE.equals(validation.get("unsupported"))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Unsupported claims block export");
        }
        return Map.of("status", "ready", "commitId", commitId, "format", body.getOrDefault("format", "pdf"));
    }

    @GetMapping("/resumes/{id}/download")
    public ResponseEntity<byte[]> downloadResume(@PathVariable String id,
                                                 @RequestParam String commitId,
                                                 @RequestParam(defaultValue = "pdf") String format) throws Exception {
        Map<String, Object> validation = resumes.validate(account(), id, commitId);
        if (ClaimValidator.hasUnsupported(castClaims(validation.get("claims")))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Unsupported claims block export");
        }
        Map<String, Object> commit = resumes.getCommit(account(), id, commitId);
        Map<String, Object> content = ResumeService.cast(commit.get("content"));
        boolean docx = "docx".equalsIgnoreCase(format);
        byte[] bytes = docx ? ResumeRenderer.docx(content) : ResumeRenderer.pdf(content);
        String filename = "resume-" + commitId + (docx ? ".docx" : ".pdf");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(docx
                        ? MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                        : MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    @GetMapping("/jobs")
    public List<Map<String, Object>> jobs() {
        return jobs.list(account());
    }

    @PostMapping("/jobs")
    public Map<String, Object> createJob(@RequestBody Map<String, Object> body) {
        return jobs.create(account(), body);
    }

    @PostMapping("/jobs/upload")
    public Map<String, Object> uploadJob(@RequestParam("file") MultipartFile file) throws Exception {
        return jobs.upload(account(), file);
    }

    @GetMapping("/jobs/{id}")
    public Map<String, Object> job(@PathVariable String id) {
        return jobs.get(account(), id);
    }

    @PutMapping("/jobs/{id}")
    public Map<String, Object> updateJob(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return jobs.update(account(), id, body);
    }

    @DeleteMapping("/jobs/{id}")
    public Map<String, Object> deleteJob(@PathVariable String id) {
        jobs.delete(account(), id);
        return Map.of("deleted", true);
    }

    @PostMapping("/jobs/{id}/analyze")
    public Map<String, Object> analyze(@PathVariable String id) {
        return jobs.analyze(account(), id);
    }

    @GetMapping("/jobs/{id}/requirements")
    public Object requirements(@PathVariable String id) {
        return jobs.get(account(), id).get("requirements");
    }

    @PutMapping("/jobs/{id}/requirements/{reqId}")
    public Map<String, Object> correct(@PathVariable String id, @PathVariable String reqId, @RequestBody Map<String, Object> body) {
        return jobs.correctRequirement(account(), id, reqId, body);
    }

    @PostMapping("/jobs/{id}/match")
    public Map<String, Object> match(@PathVariable String id) {
        return jobs.match(account(), id);
    }

    @GetMapping("/jobs/{id}/match")
    public Object matchGet(@PathVariable String id) {
        return jobs.get(account(), id).get("match");
    }

    @GetMapping("/jobs/{id}/gap-questions")
    public Object gaps(@PathVariable String id) {
        return jobs.get(account(), id).get("gapQuestions");
    }

    @PostMapping("/jobs/{id}/gap-answers")
    public Map<String, Object> gapAnswer(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return jobs.answerGap(account(), id, body);
    }

    @PostMapping("/jobs/{id}/generate-resume")
    public Map<String, Object> generate(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return jobs.generateResume(account(), id, body);
    }

    @PostMapping("/jobs/{jobId}/letters")
    public Map<String, Object> createLetter(@PathVariable String jobId, @RequestBody Map<String, Object> body) {
        return letters.create(account(), jobId, body);
    }

    @GetMapping("/letters")
    public List<Map<String, Object>> letters() {
        return letters.list(account());
    }

    @GetMapping("/letters/{id}")
    public Map<String, Object> letter(@PathVariable String id) {
        return letters.get(account(), id);
    }

    @PutMapping("/letters/{id}")
    public Map<String, Object> updateLetter(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return letters.update(account(), id, body);
    }

    @GetMapping("/applications")
    public List<Map<String, Object>> applications() {
        return applications.list(account());
    }

    @PostMapping("/applications")
    public Map<String, Object> createApplication(@RequestBody Map<String, Object> body) {
        return applications.create(account(), body);
    }

    @GetMapping("/applications/{id}")
    public Map<String, Object> application(@PathVariable String id) {
        return applications.get(account(), id);
    }

    @PutMapping("/applications/{id}")
    public Map<String, Object> updateApplication(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return applications.update(account(), id, body);
    }

    @PostMapping("/applications/{id}/activities")
    public Map<String, Object> activity(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return applications.addActivity(account(), id, body);
    }

    @PostMapping("/applications/{id}/answers")
    public Map<String, Object> answer(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return applications.saveAnswer(account(), id, body);
    }

    @GetMapping("/home")
    public Map<String, Object> home() {
        Map<String, Object> out = applications.home(account());
        out.put("completeness", profiles.completeness(account()));
        out.put("jobs", jobs.list(account()));
        out.put("resumes", resumes.list(account()));
        out.put("me", profiles.me(account()));
        return out;
    }

    @PostMapping("/extension/pairing")
    public Map<String, Object> startPairing() {
        return extensions.startPairing(account());
    }

    @PostMapping("/extension/complete")
    public Map<String, Object> completePairing(@RequestBody Map<String, Object> body) {
        return extensions.completePairing(body);
    }

    @GetMapping("/extension/installations")
    public List<Map<String, Object>> installations() {
        return extensions.list(account());
    }

    @DeleteMapping("/extension/installations/{id}")
    public Map<String, Object> revoke(@PathVariable String id) {
        extensions.revoke(account(), id);
        return Map.of("revoked", true);
    }

    @GetMapping("/extension/fill")
    public Map<String, Object> fill(@RequestHeader(value = "Authorization", required = false) String authorization,
                                    @RequestParam(required = false) String commitId) {
        String accountId;
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)
                && authorization.substring(7).trim().length() > 40) {
            accountId = extensions.accountForToken(authorization.substring(7).trim());
        } else {
            accountId = account();
        }
        return extensions.fillPayload(accountId, commitId);
    }

    private String account() {
        return currentUser.get().accountId();
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> castClaims(Object value) {
        return value instanceof List<?> list ? (List<Map<String, Object>>) list : List.of();
    }
}
