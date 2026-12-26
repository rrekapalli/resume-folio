package com.careerfolio.auth;

import com.careerfolio.CareerFolioProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CareerFolioProperties careerfolioProperties;

    public SecurityConfig(CareerFolioProperties careerfolioProperties) {
        this.careerfolioProperties = careerfolioProperties;
    }

    @Bean
    JwtEncoder jwtEncoder(AuthProperties authProperties) {
        SecretKey key = CareerFolioJwtService.hmacKey(signingKey(authProperties));
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(AuthProperties authProperties) {
        SecretKey key = CareerFolioJwtService.hmacKey(signingKey(authProperties));
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    @Order(1)
    @ConditionalOnProperty(prefix = "careerfolio.auth", name = "enabled", havingValue = "false", matchIfMissing = true)
    SecurityFilterChain permissiveSecurityFilterChain(HttpSecurity http, DevAuthFilter devAuthFilter) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .addFilterBefore(devAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    @Order(1)
    @ConditionalOnProperty(prefix = "careerfolio.auth", name = "enabled", havingValue = "true")
    SecurityFilterChain authEnabledSecurityFilterChain(HttpSecurity http,
                                                       AuthProperties authProperties,
                                                       AccountProvisioningService provisioning,
                                                       CareerFolioJwtService jwtService,
                                                       OAuthLoginCodeStore loginCodeStore,
                                                       AuthCookieSupport cookies,
                                                       ClientRegistrationRepository clients,
                                                       OAuth2AuthorizationRequestResolver authorizationRequestResolver)
            throws Exception {
        OAuth2SuccessHandler successHandler =
                new OAuth2SuccessHandler(provisioning, jwtService, authProperties, loginCodeStore, cookies);
        OAuth2FailureHandler failureHandler = new OAuth2FailureHandler(authProperties);
        HttpCookieOAuth2AuthorizationRequestRepository authRequestRepository =
                new HttpCookieOAuth2AuthorizationRequestRepository(authProperties);

        http.csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .requestCache(cache -> cache.requestCache(new NullRequestCache()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/health/**",
                                "/actuator/info",
                                "/oauth2/**",
                                "/login/oauth2/**",
                                "/v1/auth/**",
                                "/v1/extension/complete",
                                "/v1/extension/fill"
                        ).permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v1/api-docs/**").authenticated()
                        .anyRequest().authenticated())
                .oauth2Login(oauth -> oauth
                        .authorizationEndpoint(endpoint -> endpoint
                                .authorizationRequestRepository(authRequestRepository)
                                .authorizationRequestResolver(authorizationRequestResolver))
                        .successHandler(successHandler)
                        .failureHandler(failureHandler))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}))
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"message\":\"Unauthorized\"}");
                }))
                .addFilterBefore(new OAuthClientOriginFilter(authProperties), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new AccessCookieBearerFilter(cookies), BearerTokenAuthenticationFilter.class)
                .addFilterAfter(new JwtAccountFilter(), BearerTokenAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(careerfolioProperties.getCors().getOrigins().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    private static String signingKey(AuthProperties authProperties) {
        String key = authProperties.getJwtSigningKey();
        if (key == null || key.isBlank()) {
            return "dev-only-careerfolio-jwt-signing-key-32b";
        }
        return key;
    }
}
