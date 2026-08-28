package com.sisqueslabs.identity.contexts.auth.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RefreshTokenStoreTest {

    private RefreshTokenJpaRepository repository;
    private RefreshTokenStore store;

    @BeforeEach
    void setUp() {
        repository = mock(RefreshTokenJpaRepository.class);
        store = new RefreshTokenStore(
                repository, new JwtProperties("irrelevant-for-this-test-32bytes", Duration.ofMinutes(15), Duration.ofDays(30)));
    }

    @Test
    void rotatingAnUnknownTokenReturnsEmpty() {
        when(repository.findByTokenHash(any())).thenReturn(Optional.empty());

        assertThat(store.rotate("unknown-token")).isEmpty();
    }

    @Test
    void rotatingAValidTokenRevokesItAndIssuesANewOne() {
        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        RefreshTokenEntity active = new RefreshTokenEntity(
                UUID.randomUUID(), userId, tenantId, "irrelevant-hash", Instant.now().plusSeconds(3600), Instant.now());
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(active));

        Optional<RefreshTokenStore.RotatedRefreshToken> rotated = store.rotate("some-valid-token");

        assertThat(rotated).isPresent();
        assertThat(rotated.get().userId()).isEqualTo(userId);
        assertThat(rotated.get().tenantId()).isEqualTo(tenantId);
        assertThat(active.getRevokedAt()).isNotNull();
        verify(repository, never()).revokeAllActiveForUser(any(), any());
    }

    @Test
    void rotatingAnAlreadyRevokedTokenRevokesEveryActiveTokenForThatUser() {
        UUID userId = UUID.randomUUID();
        RefreshTokenEntity revoked = new RefreshTokenEntity(
                UUID.randomUUID(), userId, UUID.randomUUID(), "irrelevant-hash", Instant.now().plusSeconds(3600), Instant.now());
        revoked.revoke(Instant.now().minusSeconds(60));
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(revoked));

        assertThat(store.rotate("reused-token")).isEmpty();
        verify(repository).revokeAllActiveForUser(eq(userId), any());
    }

    @Test
    void rotatingAnExpiredTokenReturnsEmptyWithoutRevokingEverything() {
        RefreshTokenEntity expired = new RefreshTokenEntity(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "irrelevant-hash", Instant.now().minusSeconds(1), Instant.now());
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(expired));

        assertThat(store.rotate("expired-token")).isEmpty();
        verify(repository, never()).revokeAllActiveForUser(any(), any());
    }
}
