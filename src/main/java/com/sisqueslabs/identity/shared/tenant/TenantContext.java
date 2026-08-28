package com.sisqueslabs.identity.shared.tenant;

import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import org.springframework.stereotype.Component;

/**
 * Propagates the active tenant for the current request thread.
 *
 * <p>Equivalent to {@code SpaceContext} (AsyncLocalStorage) in the gardenia-api NestJS reference:
 * Spring MVC handles one request per thread synchronously, so a plain {@link ThreadLocal} is
 * sufficient here (no async context propagation needed, unlike Node's event loop).
 *
 * <p>Populated by {@code TenantResolutionFilter} (transport layer) after JWT authentication;
 * read by {@code TenantQueryFilterAspect} (Hibernate {@code @Filter} activation) and
 * {@code TenantCommandDispatchInterceptor} (Axon command metadata) in the infrastructure layer.
 */
@Component
public class TenantContext {

    private static final ThreadLocal<TenantId> CURRENT_TENANT = new ThreadLocal<>();

    public void set(TenantId tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public void clear() {
        CURRENT_TENANT.remove();
    }

    public TenantId get() {
        return CURRENT_TENANT.get();
    }

    public TenantId require() {
        TenantId tenantId = CURRENT_TENANT.get();
        if (tenantId == null) {
            throw new TenantContextMissingException();
        }
        return tenantId;
    }
}
