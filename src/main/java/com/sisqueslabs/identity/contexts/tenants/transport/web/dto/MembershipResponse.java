package com.sisqueslabs.identity.contexts.tenants.transport.web.dto;

import com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections.MembershipView;
import java.util.UUID;

public record MembershipResponse(UUID id, UUID userId, String tenantRole) {

    public static MembershipResponse from(MembershipView view) {
        return new MembershipResponse(view.getId(), view.getUserId(), view.getTenantRole());
    }
}
