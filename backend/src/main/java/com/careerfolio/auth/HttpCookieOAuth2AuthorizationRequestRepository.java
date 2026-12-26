package com.careerfolio.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.web.util.WebUtils;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HttpCookieOAuth2AuthorizationRequestRepository
        implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {

    public static final String COOKIE_NAME = "CAREERFOLIO_OAUTH2_RID";
    private static final int COOKIE_MAX_AGE_SECONDS = 180;
    private static final long TTL_SECONDS = 180;

    private record Entry(OAuth2AuthorizationRequest request, Instant expiresAt) {
    }

    private final Map<String, Entry> store = new ConcurrentHashMap<>();
    private final AuthProperties authProperties;

    public HttpCookieOAuth2AuthorizationRequestRepository(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, COOKIE_NAME);
        if (cookie == null || cookie.getValue() == null || cookie.getValue().isBlank()) {
            return null;
        }
        Entry entry = store.get(cookie.getValue().trim());
        if (entry == null || Instant.now().isAfter(entry.expiresAt())) {
            store.remove(cookie.getValue().trim());
            return null;
        }
        return entry.request();
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest,
                                         HttpServletRequest request,
                                         HttpServletResponse response) {
        if (authorizationRequest == null) {
            removeCookieAndEntry(request, response);
            return;
        }
        String id = UUID.randomUUID().toString();
        store.put(id, new Entry(authorizationRequest, Instant.now().plusSeconds(TTL_SECONDS)));
        Cookie cookie = new Cookie(COOKIE_NAME, id);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(COOKIE_MAX_AGE_SECONDS);
        cookie.setSecure(AuthCookieSupport.isSecure(request));
        cookie.setAttribute("SameSite", "Lax");
        response.addCookie(cookie);
        String origin = request.getParameter("client_origin");
        if (origin != null && OAuthClientOriginFilter.isAllowedOrigin(authProperties, origin)) {
            OAuthClientOriginFilter.writeClientOriginCookie(request, response, origin.trim().replaceAll("/$", ""));
        }
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,
                                                                 HttpServletResponse response) {
        OAuth2AuthorizationRequest authRequest = loadAuthorizationRequest(request);
        removeCookieAndEntry(request, response);
        return authRequest;
    }

    private void removeCookieAndEntry(HttpServletRequest request, HttpServletResponse response) {
        Cookie cookie = WebUtils.getCookie(request, COOKIE_NAME);
        if (cookie != null && cookie.getValue() != null) {
            store.remove(cookie.getValue().trim());
        }
        Cookie clear = new Cookie(COOKIE_NAME, "");
        clear.setPath("/");
        clear.setHttpOnly(true);
        clear.setMaxAge(0);
        clear.setSecure(AuthCookieSupport.isSecure(request));
        clear.setAttribute("SameSite", "Lax");
        response.addCookie(clear);
    }
}
