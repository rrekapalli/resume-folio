package com.careerfolio.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@ConditionalOnProperty(prefix = "careerfolio.auth", name = "enabled", havingValue = "true")
public class AuthController {

    private final CareerFolioJwtService jwtService;
    private final AccountProvisioningService provisioning;
    private final OAuthLoginCodeStore loginCodeStore;
    private final RefreshTokenStore refreshTokenStore;
    private final AuthCookieSupport cookies;

    public AuthController(CareerFolioJwtService jwtService,
                          AccountProvisioningService provisioning,
                          OAuthLoginCodeStore loginCodeStore,
                          RefreshTokenStore refreshTokenStore,
                          AuthCookieSupport cookies) {
        this.jwtService = jwtService;
        this.provisioning = provisioning;
        this.loginCodeStore = loginCodeStore;
        this.refreshTokenStore = refreshTokenStore;
        this.cookies = cookies;
    }

    @GetMapping("/exchange")
    public ResponseEntity<?> exchange(@RequestParam("code") String code,
                                      HttpServletRequest request,
                                      HttpServletResponse response) {
        return loginCodeStore.consume(code)
                .<ResponseEntity<?>>map(pair -> {
                    try {
                        Jwt jwt = jwtService.decode(pair.accessToken());
                        String accountId = jwtService.requireAccountId(jwt, CareerFolioJwtService.TOKEN_USE_ACCESS);
                        CurrentUser user = provisioning.load(accountId);
                        cookies.setAccessCookie(request, response, pair.accessToken());
                        cookies.setRefreshCookie(request, response, pair.refreshToken());
                        return ResponseEntity.ok(sessionBody(pair.accessToken(), user));
                    } catch (Exception e) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of("success", false, "message", "exchange_failed"));
                    }
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid or expired login code")));
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validate(HttpServletRequest request) {
        try {
            CurrentUser user = currentFromAccess(request);
            return ResponseEntity.ok(userBody(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Unauthorized"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        try {
            String token = cookies.readRefreshCookie(request);
            if (token == null || token.isBlank()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "No refresh token"));
            }
            Jwt jwt = jwtService.decode(token);
            String accountId = jwtService.requireAccountId(jwt, CareerFolioJwtService.TOKEN_USE_REFRESH);
            String jti = jwt.getId();
            if (jti == null || !refreshTokenStore.consume(jti, accountId)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Refresh token revoked or already used"));
            }
            CurrentUser user = provisioning.load(accountId);
            String access = jwtService.issueAccessToken(user);
            String refresh = jwtService.issueRefreshToken(user);
            cookies.setAccessCookie(request, response, access);
            cookies.setRefreshCookie(request, response, refresh);
            return ResponseEntity.ok(sessionBody(access, user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "refresh_failed"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        try {
            String refresh = cookies.readRefreshCookie(request);
            if (refresh != null && !refresh.isBlank()) {
                Jwt jwt = jwtService.decode(refresh);
                refreshTokenStore.revoke(jwt.getId());
            }
        } catch (Exception ignored) {
            // Cookie clear still proceeds if the refresh JWT is already invalid.
        }
        cookies.clear(request, response);
        return ResponseEntity.ok(Map.of("success", true));
    }

    private CurrentUser currentFromAccess(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        String token = null;
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            token = authorization.substring(7).trim();
        }
        if (token == null || token.isBlank()) {
            token = cookies.readAccessCookie(request);
        }
        if (token == null || token.isBlank()) {
            throw new JwtException("Missing access token");
        }
        Jwt jwt = jwtService.decode(token);
        String accountId = jwtService.requireAccountId(jwt, CareerFolioJwtService.TOKEN_USE_ACCESS);
        return provisioning.load(accountId);
    }

    private static Map<String, Object> sessionBody(String access, CurrentUser user) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("token", access);
        body.put("user", userBody(user));
        return body;
    }

    private static Map<String, Object> userBody(CurrentUser user) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("accountId", user.accountId());
        body.put("email", user.email());
        body.put("displayName", user.displayName());
        return body;
    }
}
