package com.sisqueslabs.identity.contexts.tenants.transport.web.dto;

import java.util.UUID;

public record CreateTenantResponse(UUID id, String name, String slug) {
}
