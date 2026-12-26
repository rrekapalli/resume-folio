package com.careerfolio.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "careerfolio.auth")
public class AuthProperties {
    private boolean enabled = false;
    private String devAccountId = "acct_local_dev";
    private String devEmail = "dev@localhost";
    private String devName = "Local Candidate";
    private int devCreditBalance = 10000;
    private String jwtSigningKey = "";
    private long accessTokenTtlSeconds = 2L * 24 * 60 * 60;
    private long refreshTokenTtlSeconds = 30L * 24 * 60 * 60;
    private String frontendOrigins = "https://careerfolio.tailce422e.ts.net";
    private String defaultFrontendOrigin = "https://careerfolio.tailce422e.ts.net";
    private String bootstrapEmail = "";
    private String bootstrapAccountId = "acct_local_dev";
    private int starterCreditBalance = 10000;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDevAccountId() {
        return devAccountId;
    }

    public void setDevAccountId(String devAccountId) {
        this.devAccountId = devAccountId;
    }

    public String getDevEmail() {
        return devEmail;
    }

    public void setDevEmail(String devEmail) {
        this.devEmail = devEmail;
    }

    public String getDevName() {
        return devName;
    }

    public void setDevName(String devName) {
        this.devName = devName;
    }

    public int getDevCreditBalance() {
        return devCreditBalance;
    }

    public void setDevCreditBalance(int devCreditBalance) {
        this.devCreditBalance = devCreditBalance;
    }

    public String getJwtSigningKey() {
        return jwtSigningKey;
    }

    public void setJwtSigningKey(String jwtSigningKey) {
        this.jwtSigningKey = jwtSigningKey;
    }

    public long getAccessTokenTtlSeconds() {
        return accessTokenTtlSeconds;
    }

    public void setAccessTokenTtlSeconds(long accessTokenTtlSeconds) {
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    public long getRefreshTokenTtlSeconds() {
        return refreshTokenTtlSeconds;
    }

    public void setRefreshTokenTtlSeconds(long refreshTokenTtlSeconds) {
        this.refreshTokenTtlSeconds = refreshTokenTtlSeconds;
    }

    public String getFrontendOrigins() {
        return frontendOrigins;
    }

    public void setFrontendOrigins(String frontendOrigins) {
        this.frontendOrigins = frontendOrigins;
    }

    public List<String> frontendOriginList() {
        List<String> out = new ArrayList<>();
        if (frontendOrigins == null || frontendOrigins.isBlank()) {
            return out;
        }
        for (String part : frontendOrigins.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                out.add(trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed);
            }
        }
        return out;
    }

    public String getDefaultFrontendOrigin() {
        return defaultFrontendOrigin;
    }

    public void setDefaultFrontendOrigin(String defaultFrontendOrigin) {
        this.defaultFrontendOrigin = defaultFrontendOrigin;
    }

    public String getBootstrapEmail() {
        return bootstrapEmail;
    }

    public void setBootstrapEmail(String bootstrapEmail) {
        this.bootstrapEmail = bootstrapEmail;
    }

    public String getBootstrapAccountId() {
        return bootstrapAccountId;
    }

    public void setBootstrapAccountId(String bootstrapAccountId) {
        this.bootstrapAccountId = bootstrapAccountId;
    }

    public int getStarterCreditBalance() {
        return starterCreditBalance;
    }

    public void setStarterCreditBalance(int starterCreditBalance) {
        this.starterCreditBalance = starterCreditBalance;
    }
}
