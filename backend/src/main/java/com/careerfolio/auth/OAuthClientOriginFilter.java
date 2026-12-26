package com.careerfolio.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class OAuthClientOriginFilter extends OncePerRequestFilter {

    public static final String CLIENT_ORIGIN_COOKIE = "CAREERFOLIO_OAUTH2_CO";
    private static final int COOKIE_MAX_AGE_SECONDS = 180;

    private final AuthProperties authProperties;

    public OAuthClientOriginFilter(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path != null && path.startsWith("/oauth2/authorization/")) {
            String origin = request.getParameter("client_origin");
            if (origin != null && isAllowedOrigin(authProperties, origin)) {
                writeClientOriginCookie(request, response, trimTrailingSlash(origin.trim()));
            }
        }
        filterChain.doFilter(request, response);
    }

    static void writeClientOriginCookie(HttpServletRequest request, HttpServletResponse response, String origin) {
        Cookie cookie = new Cookie(CLIENT_ORIGIN_COOKIE, URLEncoder.encode(origin, StandardCharsets.UTF_8));
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(COOKIE_MAX_AGE_SECONDS);
        cookie.setSecure(AuthCookieSupport.isSecure(request));
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
    }

    static String takeClientOrigin(HttpServletRequest request, HttpServletResponse response, AuthProperties props) {
        String fromCookie = null;
        Cookie cookie = WebUtils.getCookie(request, CLIENT_ORIGIN_COOKIE);
        if (cookie != null && cookie.getValue() != null && !cookie.getValue().isBlank()) {
            try {
                fromCookie = URLDecoder.decode(cookie.getValue().trim(), StandardCharsets.UTF_8);
            } catch (Exception ignored) {
                fromCookie = null;
            }
        }
        Cookie clear = new Cookie(CLIENT_ORIGIN_COOKIE, "");
        clear.setPath("/");
        clear.setHttpOnly(true);
        clear.setMaxAge(0);
        clear.setSecure(AuthCookieSupport.isSecure(request));
        clear.setAttribute("SameSite", "Lax");
        response.addCookie(clear);
        if (fromCookie != null && isAllowedOrigin(props, fromCookie)) {
            return trimTrailingSlash(fromCookie.trim());
        }
        return props.getDefaultFrontendOrigin();
    }

    static boolean isAllowedOrigin(AuthProperties authProperties, String origin) {
        if (origin == null || origin.isBlank()) {
            return false;
        }
        String normalized = trimTrailingSlash(origin.trim());
        for (String allowed : authProperties.frontendOriginList()) {
            if (allowed.equalsIgnoreCase(normalized)) {
                return true;
            }
        }
        try {
            URI uri = URI.create(normalized);
            String host = uri.getHost();
            return host != null && host.endsWith(".ts.net");
        } catch (Exception e) {
            return false;
        }
    }

    private static String trimTrailingSlash(String s) {
        if (s == null) {
            return "";
        }
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }
}
