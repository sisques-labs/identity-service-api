package com.sisqueslabs.identity.contexts.auth.transport.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank String refreshToken) {
}
