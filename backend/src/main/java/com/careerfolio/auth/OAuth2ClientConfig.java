package com.careerfolio.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Personal Microsoft accounts (Outlook/Live/Hotmail) plus Google.
 * Do not use {@code ClientRegistrations.fromIssuerLocation(.../consumers/v2.0)}:
 * Microsoft discovery returns issuer {@code .../9188040d-6c67-4c5b-b112-36a304b66dad/v2.0}.
 */
@Configuration
@ConditionalOnProperty(prefix = "careerfolio.auth", name = "enabled", havingValue = "true")
public class OAuth2ClientConfig {

    private static final Logger log = LoggerFactory.getLogger(OAuth2ClientConfig.class);
    private static final String CONSUMERS_ISSUER =
            "https://login.microsoftonline.com/9188040d-6c67-4c5b-b112-36a304b66dad/v2.0";

    @Bean
    ClientRegistrationRepository clientRegistrationRepository(
            @Value("${MICROSOFT_CLIENT_ID:}") String microsoftClientId,
            @Value("${MICROSOFT_CLIENT_SECRET:}") String microsoftClientSecret,
            @Value("${GOOGLE_CLIENT_ID:}") String googleClientId,
            @Value("${GOOGLE_CLIENT_SECRET:}") String googleClientSecret) {
        if (microsoftClientId == null || microsoftClientId.isBlank()) {
            throw new IllegalStateException("MICROSOFT_CLIENT_ID is required when careerfolio.auth.enabled=true");
        }
        if (microsoftClientSecret == null || microsoftClientSecret.isBlank()) {
            throw new IllegalStateException("MICROSOFT_CLIENT_SECRET is required when careerfolio.auth.enabled=true");
        }
        String redirectUri = "{baseUrl}/login/oauth2/code/{registrationId}";
        List<ClientRegistration> registrations = new ArrayList<>();
        registrations.add(ClientRegistration.withRegistrationId("microsoft")
                .clientId(microsoftClientId.trim())
                .clientSecret(microsoftClientSecret.trim())
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri(redirectUri)
                .scope("openid", "profile", "email", "User.Read")
                .authorizationUri("https://login.microsoftonline.com/consumers/oauth2/v2.0/authorize")
                .tokenUri("https://login.microsoftonline.com/consumers/oauth2/v2.0/token")
                .jwkSetUri("https://login.microsoftonline.com/consumers/discovery/v2.0/keys")
                .issuerUri(CONSUMERS_ISSUER)
                .userInfoUri("https://graph.microsoft.com/oidc/userinfo")
                .userNameAttributeName(IdTokenClaimNames.SUB)
                .clientName("Microsoft")
                .build());
        if (googleClientId != null && !googleClientId.isBlank()) {
            if (googleClientSecret == null || googleClientSecret.isBlank()) {
                throw new IllegalStateException("GOOGLE_CLIENT_SECRET is required when GOOGLE_CLIENT_ID is set");
            }
            registrations.add(ClientRegistration.withRegistrationId("google")
                    .clientId(googleClientId.trim())
                    .clientSecret(googleClientSecret.trim())
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .redirectUri(redirectUri)
                    .scope("openid", "profile", "email")
                    .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                    .tokenUri("https://oauth2.googleapis.com/token")
                    .jwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                    .issuerUri("https://accounts.google.com")
                    .userInfoUri("https://openidconnect.googleapis.com/v1/userinfo")
                    .userNameAttributeName(IdTokenClaimNames.SUB)
                    .clientName("Google")
                    .build());
            log.info("Google OAuth2 client registration enabled");
        } else {
            log.warn("GOOGLE_CLIENT_ID is blank; Google sign-in is disabled");
        }
        return new InMemoryClientRegistrationRepository(registrations);
    }

    @Bean
    OAuth2AuthorizationRequestResolver careerfolioAuthorizationRequestResolver(
            ClientRegistrationRepository clientRegistrationRepository) {
        return new ProviderOAuth2AuthorizationRequestResolver(clientRegistrationRepository);
    }

    static final class ProviderOAuth2AuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {
        private final DefaultOAuth2AuthorizationRequestResolver delegate;

        ProviderOAuth2AuthorizationRequestResolver(ClientRegistrationRepository clients) {
            this.delegate = new DefaultOAuth2AuthorizationRequestResolver(clients, "/oauth2/authorization");
        }

        @Override
        public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
            return customize(delegate.resolve(request));
        }

        @Override
        public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
            return customize(delegate.resolve(request, clientRegistrationId));
        }

        private static OAuth2AuthorizationRequest customize(OAuth2AuthorizationRequest request) {
            if (request == null) {
                return null;
            }
            Object registration = request.getAttribute(OAuth2ParameterNames.REGISTRATION_ID);
            String registrationId = registration != null ? registration.toString() : "";
            Map<String, Object> extra = new LinkedHashMap<>(request.getAdditionalParameters());
            extra.remove("prompt");
            extra.remove("domain_hint");
            if ("microsoft".equals(registrationId)) {
                extra.put("domain_hint", "consumers");
            } else if ("google".equals(registrationId)) {
                extra.put("prompt", "select_account");
            }
            return OAuth2AuthorizationRequest.from(request).additionalParameters(extra).build();
        }
    }
}
