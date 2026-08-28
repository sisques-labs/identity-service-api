package com.sisqueslabs.identity.contexts.auth.transport.web.dto;

/** {@code refreshToken} is null when the account has no active tenant yet (see AuthApplicationService). */
public record TokenResponse(String accessToken, String refreshToken) {
}
