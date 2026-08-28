package com.sisqueslabs.identity.contexts.auth.domain.ports;

import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;

/**
 * Auth-shaped view of a membership — deliberately not {@code tenants}' {@code MembershipView}
 * (a JPA entity) or its {@code TenantRole} enum, to keep {@code auth} decoupled from how {@code
 * tenants} models or persists membership. {@code tenantRole} is a plain string for the same
 * reason {@link com.sisqueslabs.identity.contexts.auth.infrastructure.security.AccessTokenClaims}
 * is: it only needs to round-trip into a JWT claim, not be type-safe within auth's own domain.
 */
public record TenantMembershipView(TenantId tenantId, String tenantRole) {
}
