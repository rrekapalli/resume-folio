package com.careerfolio.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2SuccessHandler.class);

    private final AccountProvisioningService provisioning;
    private final CareerFolioJwtService jwtService;
    private final AuthProperties authProperties;
    private final OAuthLoginCodeStore loginCodeStore;
    private final AuthCookieSupport cookies;

    public OAuth2SuccessHandler(AccountProvisioningService provisioning,
                                CareerFolioJwtService jwtService,
                                AuthProperties authProperties,
                                OAuthLoginCodeStore loginCodeStore,
                                AuthCookieSupport cookies) {
        this.provisioning = provisioning;
        this.jwtService = jwtService;
        this.authProperties = authProperties;
        this.loginCodeStore = loginCodeStore;
        this.cookies = cookies;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        String origin = OAuthClientOriginFilter.takeClientOrigin(request, response, authProperties);
        if (!(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            response.sendRedirect(origin + "/login?error=oauth");
            return;
        }
        try {
            CurrentUser user = provisioning.upsertFromOidc(oidcUser);
            String access = jwtService.issueAccessToken(user);
            String refresh = jwtService.issueRefreshToken(user);
            String code = loginCodeStore.put(access, refresh);
            cookies.setAccessCookie(request, response, access);
            cookies.setRefreshCookie(request, response, refresh);
            String target = UriComponentsBuilder
                    .fromUriString(origin + "/")
                    .queryParam("careerfolio_code", code)
                    .queryParam("ngsw-bypass", "1")
                    .build()
                    .encode()
                    .toUriString();
            log.info("OAuth login ok accountId={}", user.accountId());
            response.sendRedirect(target);
        } catch (UnverifiedEmailException e) {
            cookies.clear(request, response);
            response.sendRedirect(origin + "/login?error=unverified_email");
        } catch (Exception e) {
            log.warn("OAuth login failed: {}", e.getMessage());
            cookies.clear(request, response);
            response.sendRedirect(origin + "/login?error=oauth");
        }
    }
}
