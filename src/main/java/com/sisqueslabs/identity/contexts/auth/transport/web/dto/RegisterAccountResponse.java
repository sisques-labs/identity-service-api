package com.sisqueslabs.identity.contexts.auth.transport.web.dto;

import java.util.UUID;

public record RegisterAccountResponse(UUID id, String email) {
}
