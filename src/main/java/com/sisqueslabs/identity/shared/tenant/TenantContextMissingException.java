package com.sisqueslabs.identity.shared.tenant;

/**
 * Thrown by {@link TenantContext#require()} when a tenant-scoped operation runs without an
 * active tenant in context (e.g. TenantResolutionFilter never ran, or ran but the JWT carried
 * no tenant_id claim).
 */
public class TenantContextMissingException extends RuntimeException {

    public TenantContextMissingException() {
        super("No active tenant in the current request context");
    }
}
