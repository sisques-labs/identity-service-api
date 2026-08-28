package com.sisqueslabs.identity.contexts.auth.infrastructure.security;

import java.util.UUID;

/**
 * Deliberately primitive-typed (not {@code Email}/{@code AppRole}/{@code TenantRole} VOs): the
 * JWT claim set is a technical concern shared by the {@code auth} and {@code tenants} contexts at
 * login time, and typing it against either context's domain objects would couple this class to
 * both. {@code tenantId}/{@code tenantRole} are nullable — an account with no tenant yet gets a
 * token without them.
 */
public record AccessTokenClaims(UUID userId, String email, String appRole, UUID tenantId, String tenantRole) {
}
