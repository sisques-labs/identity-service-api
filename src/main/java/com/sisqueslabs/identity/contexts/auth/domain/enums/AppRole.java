package com.sisqueslabs.identity.contexts.auth.domain.enums;

/**
 * Application-wide role, signed into the JWT at token issuance and enforced statelessly by
 * {@code @RequireAppRole} at the transport boundary. Distinct from a tenant's {@code TenantRole}
 * (OWNER/ADMIN/MEMBER), which is scoped to a single tenant's membership.
 */
public enum AppRole {
    ADMIN,
    USER
}
