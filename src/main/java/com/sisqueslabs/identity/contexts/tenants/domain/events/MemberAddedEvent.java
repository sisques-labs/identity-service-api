package com.sisqueslabs.identity.contexts.tenants.domain.events;

import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.MembershipId;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;

public record MemberAddedEvent(
        MembershipId membershipId,
        TenantId tenantId,
        UserId userId,
        TenantRole tenantRole) {
}
