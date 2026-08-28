package com.sisqueslabs.identity.contexts.tenants.domain.enums;

/**
 * Role scoped to a single tenant's membership. Distinct from auth's {@code AppRole}
 * (ADMIN/USER), which is application-wide.
 */
public enum TenantRole {
    OWNER,
    ADMIN,
    MEMBER
}
