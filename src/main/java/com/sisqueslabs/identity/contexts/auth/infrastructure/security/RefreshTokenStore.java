package com.sisqueslabs.identity.contexts.auth.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Issues, rotates and revokes opaque refresh tokens (plan section 6). The raw token is only ever
 * returned to the caller once, at issuance/rotation time — only its SHA-256 hash is persisted, so
 * a leaked database dump doesn't hand out usable tokens.
 *
 * <p>Rotation follows the OWASP refresh-token-rotation pattern: every {@link #rotate} call
 * revokes the presented token and issues a brand-new one. Presenting an already-revoked token is
 * treated as reuse (stolen/replayed token) and revokes every other active token for that user as
 * a precaution, forcing re-authentication everywhere.
 */
@Component
public class RefreshTokenStore {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TOKEN_BYTE_LENGTH = 32;

    private final RefreshTokenJpaRepository repository;
    private final Duration refreshTokenTtl;

    public RefreshTokenStore(RefreshTokenJpaRepository repository, JwtProperties jwtProperties) {
        this.repository = repository;
        this.refreshTokenTtl = jwtProperties.refreshTokenTtl();
    }

    public record IssuedRefreshToken(String rawToken, Instant expiresAt) {
    }

    public record RotatedRefreshToken(UUID userId, UUID tenantId, IssuedRefreshToken next) {
    }

    @Transactional
    public IssuedRefreshToken issue(UUID userId, UUID tenantId) {
        String rawToken = generateRawToken();
        Instant now = Instant.now();
        Instant expiresAt = now.plus(refreshTokenTtl);
        repository.save(new RefreshTokenEntity(UUID.randomUUID(), userId, tenantId, hash(rawToken), expiresAt, now));
        return new IssuedRefreshToken(rawToken, expiresAt);
    }

    /** Empty if the token is unknown, expired, or already revoked (reuse — see class doc). */
    @Transactional
    public Optional<RotatedRefreshToken> rotate(String rawToken) {
        Optional<RefreshTokenEntity> found = repository.findByTokenHash(hash(rawToken));
        if (found.isEmpty()) {
            return Optional.empty();
        }

        RefreshTokenEntity entity = found.get();
        Instant now = Instant.now();

        if (entity.getRevokedAt() != null) {
            repository.revokeAllActiveForUser(entity.getUserId(), now);
            return Optional.empty();
        }
        if (entity.getExpiresAt().isBefore(now)) {
            return Optional.empty();
        }

        entity.revoke(now);
        repository.save(entity);

        IssuedRefreshToken next = issue(entity.getUserId(), entity.getTenantId());
        return Optional.of(new RotatedRefreshToken(entity.getUserId(), entity.getTenantId(), next));
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        repository.revokeAllActiveForUser(userId, Instant.now());
    }

    private static String generateRawToken() {
        byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed available on every JDK distribution (JLS-mandated algorithm)
            throw new IllegalStateException(e);
        }
    }
}
