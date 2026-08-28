package com.sisqueslabs.identity.contexts.tenants.domain.events;

import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantName;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantSlug;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;

public record TenantCreatedEvent(TenantId tenantId, TenantName name, TenantSlug slug) {
}
