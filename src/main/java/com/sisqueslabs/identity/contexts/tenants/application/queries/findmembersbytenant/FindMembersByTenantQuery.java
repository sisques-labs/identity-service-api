package com.sisqueslabs.identity.contexts.tenants.application.queries.findmembersbytenant;

import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;

public record FindMembersByTenantQuery(TenantId tenantId) {
}
