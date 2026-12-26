package com.careerfolio.auth;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Service
public class CareerFolioJwtService {

    public static final String CLAIM_TOKEN_USE = "token_use";
    public static final String TOKEN_USE_ACCESS = "access";
    public static final String TOKEN_USE_REFRESH = "refresh";
    public static final String CLAIM_EMAIL = "email";
    public static final String CLAIM_NAME = "name";

    private final AuthProperties authProperties;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final RefreshTokenStore refreshTokenStore;

    public CareerFolioJwtService(AuthProperties authProperties,
                            JwtEncoder jwtEncoder,
                            JwtDecoder jwtDecoder,
                            RefreshTokenStore refreshTokenStore) {
        this.authProperties = authProperties;
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.refreshTokenStore = refreshTokenStore;
    }

    public static SecretKey hmacKey(String signingKey) {
        byte[] bytes = signingKey.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(bytes, 0, padded, 0, bytes.length);
            bytes = padded;
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    public String issueAccessToken(CurrentUser user) {
        return issue(user, TOKEN_USE_ACCESS, authProperties.getAccessTokenTtlSeconds(), false);
    }

    public String issueRefreshToken(CurrentUser user) {
        return issue(user, TOKEN_USE_REFRESH, authProperties.getRefreshTokenTtlSeconds(), true);
    }

    private String issue(CurrentUser user, String tokenUse, long ttlSeconds, boolean registerRefresh) {
        Instant now = Instant.now();
        String jti = UUID.randomUUID().toString();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("careerfolio")
                .id(jti)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(ttlSeconds))
                .subject(user.accountId())
                .claim(CLAIM_TOKEN_USE, tokenUse)
                .claim(CLAIM_EMAIL, user.email())
                .claim(CLAIM_NAME, user.displayName())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        if (registerRefresh) {
            refreshTokenStore.store(jti, user.accountId(), token, now.plusSeconds(ttlSeconds));
        }
        return token;
    }

    public Jwt decode(String token) {
        return jwtDecoder.decode(token);
    }

    public String requireAccountId(Jwt jwt, String expectedUse) {
        String use = jwt.getClaimAsString(CLAIM_TOKEN_USE);
        if (use == null) {
            use = TOKEN_USE_ACCESS;
        }
        if (!expectedUse.equals(use)) {
            throw new JwtException("Unexpected token_use: " + use);
        }
        return jwt.getSubject();
    }
}
