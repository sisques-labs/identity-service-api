package com.sisqueslabs.identity.contexts.auth.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

/**
 * Issues and validates access tokens (plan section 6). Access tokens are short-lived and
 * stateless (HS256, jjwt) — deliberately NOT how refresh tokens work: those are opaque, persisted
 * and revocable ({@code RefreshTokenStore}), because a stateless JWT can't be revoked before its
 * own expiry without a blocklist, which ends up needing the same table anyway.
 */
@Component
public class JwtService {

    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_APP_ROLE = "role";
    private static final String CLAIM_TENANT_ID = "tenant_id";
    private static final String CLAIM_TENANT_ROLE = "tenant_role";

    private final SecretKey signingKey;
    private final java.time.Duration accessTokenTtl;

    public JwtService(JwtProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtl = properties.accessTokenTtl();
    }

    public String issueAccessToken(AccessTokenClaims claims) {
        Instant now = Instant.now();
        JwtBuilder builder = Jwts.builder()
                .subject(claims.userId().toString())
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_EMAIL, claims.email())
                .claim(CLAIM_APP_ROLE, claims.appRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTokenTtl)));

        if (claims.tenantId() != null) {
            builder = builder.claim(CLAIM_TENANT_ID, claims.tenantId().toString());
        }
        if (claims.tenantRole() != null) {
            builder = builder.claim(CLAIM_TENANT_ROLE, claims.tenantRole());
        }

        return builder.signWith(signingKey).compact();
    }

    /** Empty on any validation failure (expired, tampered, malformed) — never throws. */
    public Optional<AccessTokenClaims> parseAccessToken(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(signingKey).build()
                    .parseSignedClaims(token)
                    .getPayload();

            String tenantIdRaw = claims.get(CLAIM_TENANT_ID, String.class);
            return Optional.of(new AccessTokenClaims(
                    UUID.fromString(claims.getSubject()),
                    claims.get(CLAIM_EMAIL, String.class),
                    claims.get(CLAIM_APP_ROLE, String.class),
                    tenantIdRaw == null ? null : UUID.fromString(tenantIdRaw),
                    claims.get(CLAIM_TENANT_ROLE, String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
