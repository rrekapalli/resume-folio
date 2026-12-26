package com.careerfolio.evidence;

import com.careerfolio.CareerFolioProperties;
import com.careerfolio.Ids;
import com.careerfolio.Jsons;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class EvidenceService {
    private static final Set<String> ALLOWED = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/msword",
            "text/plain",
            "image/png",
            "image/jpeg");

    private final JdbcTemplate jdbc;
    private final CareerFolioProperties properties;

    public EvidenceService(JdbcTemplate jdbc, CareerFolioProperties properties) {
        this.jdbc = jdbc;
        this.properties = properties;
    }

    public List<Map<String, Object>> listEvidence(String accountId) {
        return jdbc.query("""
                SELECT id, title, kind, document_id, notes, created_at FROM evidence_record
                WHERE account_id = ? ORDER BY created_at DESC
                """, (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("title", rs.getString("title"));
            row.put("kind", rs.getString("kind"));
            row.put("documentId", rs.getString("document_id"));
            row.put("notes", rs.getString("notes"));
            row.put("links", links(accountId, rs.getString("id")));
            return row;
        }, accountId);
    }

    public Map<String, Object> createEvidence(String accountId, Map<String, Object> body) {
        String id = Ids.id("evd_");
        jdbc.update("""
                INSERT INTO evidence_record (id, account_id, title, kind, document_id, notes)
                VALUES (?, ?, ?, ?, ?, ?)
                """, id, accountId, Jsons.str(body, "title"), blank(Jsons.str(body, "kind"), "note"),
                emptyToNull(Jsons.str(body, "documentId")), Jsons.str(body, "notes"));
        if (body.get("recordType") != null && body.get("recordId") != null) {
            link(accountId, id, Jsons.str(body, "recordType"), Jsons.str(body, "recordId"));
        }
        return getEvidence(accountId, id);
    }

    public Map<String, Object> getEvidence(String accountId, String id) {
        return listEvidence(accountId).stream().filter(r -> id.equals(r.get("id"))).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evidence not found"));
    }

    public void deleteEvidence(String accountId, String id) {
        int n = jdbc.update("DELETE FROM evidence_record WHERE id = ? AND account_id = ?", id, accountId);
        if (n == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evidence not found");
        }
    }

    public Map<String, Object> link(String accountId, String evidenceId, String recordType, String recordId) {
        getEvidence(accountId, evidenceId);
        jdbc.update("""
                INSERT INTO evidence_link (id, account_id, evidence_id, record_type, record_id)
                VALUES (?, ?, ?, ?, ?)
                """, Ids.id("evl_"), accountId, evidenceId, recordType, recordId);
        return getEvidence(accountId, evidenceId);
    }

    public List<Map<String, Object>> listDocuments(String accountId) {
        return jdbc.query("""
                SELECT id, filename, content_type, byte_size, created_at FROM candidate_document
                WHERE account_id = ? ORDER BY created_at DESC
                """, (rs, i) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("filename", rs.getString("filename"));
            row.put("contentType", rs.getString("content_type"));
            row.put("byteSize", rs.getLong("byte_size"));
            return row;
        }, accountId);
    }

    public Map<String, Object> upload(String accountId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Choose a file");
        }
        if (file.getSize() > properties.getStorage().getMaxFileBytes()) {
            throw new IllegalArgumentException("File exceeds the 15 MB limit");
        }
        String type = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        if (!ALLOWED.contains(type) && !filenameOk(file.getOriginalFilename())) {
            throw new IllegalArgumentException("Unsupported file type");
        }
        String id = Ids.id("doc_");
        Path dir = Path.of(properties.getStorage().getRoot(), accountId);
        Files.createDirectories(dir);
        String safe = (file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename()).replaceAll("[^a-zA-Z0-9._-]", "_");
        Path dest = dir.resolve(id + "-" + safe);
        file.transferTo(dest);
        jdbc.update("""
                INSERT INTO candidate_document (id, account_id, filename, content_type, byte_size, storage_path)
                VALUES (?, ?, ?, ?, ?, ?)
                """, id, accountId, safe, type, file.getSize(), dest.toAbsolutePath().toString());
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("filename", safe);
        row.put("contentType", type);
        row.put("byteSize", file.getSize());
        return row;
    }

    public Resource download(String accountId, String id) {
        String path = jdbc.query("SELECT storage_path FROM candidate_document WHERE id = ? AND account_id = ?",
                rs -> rs.next() ? rs.getString(1) : null, id, accountId);
        if (path == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
        }
        return new FileSystemResource(path);
    }

    public Map<String, Object> documentMeta(String accountId, String id) {
        return jdbc.query("""
                SELECT id, filename, content_type, byte_size FROM candidate_document WHERE id = ? AND account_id = ?
                """, rs -> {
            if (!rs.next()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getString("id"));
            row.put("filename", rs.getString("filename"));
            row.put("contentType", rs.getString("content_type"));
            row.put("byteSize", rs.getLong("byte_size"));
            return row;
        }, id, accountId);
    }

    public void deleteDocument(String accountId, String id) throws IOException {
        String path = jdbc.query("SELECT storage_path FROM candidate_document WHERE id = ? AND account_id = ?",
                rs -> rs.next() ? rs.getString(1) : null, id, accountId);
        if (path == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
        }
        jdbc.update("DELETE FROM candidate_document WHERE id = ? AND account_id = ?", id, accountId);
        Files.deleteIfExists(Path.of(path));
    }

    private List<Map<String, Object>> links(String accountId, String evidenceId) {
        return jdbc.query("""
                SELECT record_type, record_id FROM evidence_link WHERE account_id = ? AND evidence_id = ?
                """, (rs, i) -> Map.of("recordType", rs.getString(1), "recordId", rs.getString(2)), accountId, evidenceId);
    }

    private static boolean filenameOk(String name) {
        if (name == null) return false;
        String lower = name.toLowerCase();
        return lower.endsWith(".pdf") || lower.endsWith(".docx") || lower.endsWith(".doc")
                || lower.endsWith(".txt") || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg");
    }

    private static String blank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
