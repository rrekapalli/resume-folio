package com.careerfolio.auth;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PreferencesService {

    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {
    };

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public PreferencesService(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public Map<String, Object> get(String accountId) {
        String json = jdbc.query("""
                SELECT preferences_json::text FROM preferences WHERE account_id = ?
                """, rs -> rs.next() ? rs.getString(1) : null, accountId);
        if (json == null || json.isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            Map<String, Object> parsed = mapper.readValue(json, MAP);
            return parsed == null ? new LinkedHashMap<>() : parsed;
        } catch (JsonProcessingException e) {
            return new LinkedHashMap<>();
        }
    }

    public Map<String, Object> put(String accountId, Map<String, Object> body) {
        Map<String, Object> next = body == null ? new LinkedHashMap<>() : new LinkedHashMap<>(body);
        String json;
        try {
            json = mapper.writeValueAsString(next);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("preferences must be a JSON object");
        }
        jdbc.update("""
                INSERT INTO preferences (account_id, preferences_json, updated_at)
                VALUES (?, ?::jsonb, now())
                ON CONFLICT (account_id) DO UPDATE
                SET preferences_json = EXCLUDED.preferences_json, updated_at = now()
                """, accountId, json);
        return get(accountId);
    }
}
