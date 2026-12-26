package com.careerfolio.ai;

import com.careerfolio.CareerFolioProperties;
import com.careerfolio.Ids;
import com.careerfolio.Jsons;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiGateway {
    private static final Logger log = LoggerFactory.getLogger(AiGateway.class);

    private final CareerFolioProperties properties;
    private final ObjectMapper mapper;
    private final JdbcTemplate jdbc;
    private final RestClient rest;

    public AiGateway(CareerFolioProperties properties, ObjectMapper mapper, JdbcTemplate jdbc) {
        this.properties = properties;
        this.mapper = mapper;
        this.jdbc = jdbc;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(8));
        factory.setReadTimeout(Duration.ofSeconds(90));
        this.rest = RestClient.builder().requestFactory(factory).build();
    }

    public boolean consent(String accountId) {
        Boolean consent = jdbc.query("SELECT consent_ai FROM account WHERE id = ?",
                rs -> rs.next() && rs.getBoolean(1), accountId);
        return Boolean.TRUE.equals(consent);
    }

    public void requireConsent(String accountId) {
        if (!consent(accountId)) {
            throw new IllegalStateException("AI consent is required before a model call");
        }
    }

    public Map<String, Object> settings(String accountId) {
        return jdbc.query("""
                SELECT provider, model, consent_ai FROM account_ai_settings WHERE account_id = ?
                """, rs -> {
            Map<String, Object> row = new LinkedHashMap<>();
            if (!rs.next()) {
                row.put("provider", defaultProvider());
                row.put("model", defaultModel());
                row.put("consentAi", false);
                return row;
            }
            row.put("provider", rs.getString("provider"));
            row.put("model", rs.getString("model"));
            row.put("consentAi", rs.getBoolean("consent_ai"));
            row.put("available", available());
            return row;
        }, accountId);
    }

    public Map<String, Object> saveSettings(String accountId, Map<String, Object> body) {
        boolean consent = Jsons.bool(body, "consentAi");
        String provider = Jsons.str(body, "provider");
        if (provider.isBlank()) provider = defaultProvider();
        String model = Jsons.str(body, "model");
        if (model.isBlank()) model = defaultModel();
        jdbc.update("UPDATE account SET consent_ai = ? WHERE id = ?", consent, accountId);
        jdbc.update("""
                INSERT INTO account_ai_settings (account_id, provider, model, consent_ai, updated_at)
                VALUES (?, ?, ?, ?, now())
                ON CONFLICT (account_id) DO UPDATE SET provider = EXCLUDED.provider, model = EXCLUDED.model,
                    consent_ai = EXCLUDED.consent_ai, updated_at = now()
                """, accountId, provider, model, consent);
        return settings(accountId);
    }

    public String complete(String accountId, String kind, String system, String user) {
        requireConsent(accountId);
        String provider = defaultProvider();
        String model = defaultModel();
        Map<String, Object> settings = settings(accountId);
        if (settings.get("provider") != null) provider = String.valueOf(settings.get("provider"));
        if (settings.get("model") != null) model = String.valueOf(settings.get("model"));
        String text;
        try {
            if ("openai".equals(provider) && hasOpenAi()) {
                text = openAi(model, system, user);
            } else if (ollamaConfigured()) {
                text = ollama(model, system, user);
                provider = "ollama";
            } else if (hasOpenAi()) {
                text = openAi(model, system, user);
                provider = "openai";
            } else {
                throw new IllegalStateException("No AI provider is configured");
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.warn("AI call failed: {}", e.getMessage());
            throw new IllegalStateException("The model call failed");
        }
        jdbc.update("""
                INSERT INTO ai_generation_run (id, account_id, kind, provider, model, prompt_version)
                VALUES (?, ?, ?, ?, ?, 'v1')
                """, Ids.id("air_"), accountId, kind, provider, model);
        jdbc.update("""
                INSERT INTO usage_event (id, account_id, kind, tokens)
                VALUES (?, ?, ?, ?)
                """, Ids.id("use_"), accountId, kind, Math.max(1, (system.length() + user.length() + text.length()) / 4));
        return text;
    }

    public boolean available() {
        return ollamaConfigured() || hasOpenAi();
    }

    private String ollama(String model, String system, String user) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("stream", false);
        body.put("messages", List.of(
                Map.of("role", "system", "content", system),
                Map.of("role", "user", "content", user)));
        String raw = rest.post()
                .uri(trim(properties.getOllama().getBaseUrl()) + "/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
        JsonNode node = read(raw);
        return node.path("message").path("content").asText("");
    }

    private String openAi(String model, String system, String user) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("messages", List.of(
                Map.of("role", "system", "content", system),
                Map.of("role", "user", "content", user)));
        String raw = rest.post()
                .uri(trim(properties.getOpenai().getBaseUrl()) + "/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + properties.getOpenai().getApiKey())
                .body(body)
                .retrieve()
                .body(String.class);
        JsonNode node = read(raw);
        return node.path("choices").path(0).path("message").path("content").asText("");
    }

    private JsonNode read(String raw) {
        try {
            return mapper.readTree(raw == null ? "{}" : raw);
        } catch (Exception e) {
            throw new IllegalStateException("The model returned unreadable JSON");
        }
    }

    private boolean ollamaConfigured() {
        String url = properties.getOllama().getBaseUrl();
        return url != null && !url.isBlank();
    }

    private boolean hasOpenAi() {
        String key = properties.getOpenai().getApiKey();
        return key != null && !key.isBlank();
    }

    private String defaultProvider() {
        if (ollamaConfigured() && !hasOpenAi()) return "ollama";
        if (hasOpenAi()) return "openai";
        return "ollama";
    }

    private String defaultModel() {
        return hasOpenAi() && !ollamaConfigured() ? properties.getOpenai().getModel() : properties.getOllama().getModel();
    }

    private static String trim(String url) {
        if (url == null) return "";
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
