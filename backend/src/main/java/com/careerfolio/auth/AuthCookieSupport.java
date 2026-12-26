package com.careerfolio.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class AuthCookieSupport {

    public static final String ACCESS_COOKIE = "careerfolio_access";
    public static final String REFRESH_COOKIE = "careerfolio_refresh";

    private final AuthProperties authProperties;

    public AuthCookieSupport(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public void setAccessCookie(HttpServletRequest request, HttpServletResponse response, String accessToken) {
        write(request, response, ACCESS_COOKIE, accessToken, "/", authProperties.getAccessTokenTtlSeconds());
    }

    public void setRefreshCookie(HttpServletRequest request, HttpServletResponse response, String refreshToken) {
        write(request, response, REFRESH_COOKIE, refreshToken, "/v1/auth", authProperties.getRefreshTokenTtlSeconds());
    }

    public void clear(HttpServletRequest request, HttpServletResponse response) {
        write(request, response, ACCESS_COOKIE, "", "/", 0);
        write(request, response, REFRESH_COOKIE, "", "/v1/auth", 0);
    }

    public String readAccessCookie(HttpServletRequest request) {
        return read(request, ACCESS_COOKIE);
    }

    public String readRefreshCookie(HttpServletRequest request) {
        return read(request, REFRESH_COOKIE);
    }

    private void write(HttpServletRequest request, HttpServletResponse response, String name, String value,
                       String path, long maxAge) {
        ResponseCookie cookie = ResponseCookie.from(name, value == null ? "" : value)
                .httpOnly(true)
                .secure(isSecure(request))
                .sameSite("Lax")
                .path(path)
                .maxAge(Math.max(0, maxAge))
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    private static String read(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                return cookie.getValue();
            }
        }
        return null;
    }

    static boolean isSecure(HttpServletRequest request) {
        if (request.isSecure()) {
            return true;
        }
        String proto = request.getHeader("X-Forwarded-Proto");
        return proto != null && proto.equalsIgnoreCase("https");
    }
}
