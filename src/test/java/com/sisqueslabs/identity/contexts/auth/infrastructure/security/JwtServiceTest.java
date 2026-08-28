package com.sisqueslabs.identity.contexts.auth.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            new JwtProperties("test-secret-at-least-32-bytes-long!!", Duration.ofMinutes(15), Duration.ofDays(30)));

    @Test
    void roundTripsAllClaims() {
        AccessTokenClaims issued = new AccessTokenClaims(
                UUID.randomUUID(), "ada@example.com", "USER", UUID.randomUUID(), "OWNER");

        String token = jwtService.issueAccessToken(issued);
        Optional<AccessTokenClaims> parsed = jwtService.parseAccessToken(token);

        assertThat(parsed).contains(issued);
    }

    @Test
    void omitsTenantClaimsWhenAccountHasNoActiveTenant() {
        AccessTokenClaims issued = new AccessTokenClaims(UUID.randomUUID(), "ada@example.com", "USER", null, null);

        String token = jwtService.issueAccessToken(issued);

        assertThat(jwtService.parseAccessToken(token)).contains(issued);
    }

    @Test
    void rejectsATamperedToken() {
        String token = jwtService.issueAccessToken(
                new AccessTokenClaims(UUID.randomUUID(), "ada@example.com", "USER", null, null));

        assertThat(jwtService.parseAccessToken(token + "tampered")).isEmpty();
    }

    @Test
    void rejectsATokenSignedWithADifferentSecret() {
        JwtService otherService = new JwtService(
                new JwtProperties("a-completely-different-secret-32b", Duration.ofMinutes(15), Duration.ofDays(30)));
        String token = otherService.issueAccessToken(
                new AccessTokenClaims(UUID.randomUUID(), "ada@example.com", "USER", null, null));

        assertThat(jwtService.parseAccessToken(token)).isEmpty();
    }
}
