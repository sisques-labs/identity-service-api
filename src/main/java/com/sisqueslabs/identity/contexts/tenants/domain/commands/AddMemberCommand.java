package com.sisqueslabs.identity.contexts.tenants.domain.commands;

import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.MembershipId;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record AddMemberCommand(
        @TargetAggregateIdentifier MembershipId membershipId,
        TenantId tenantId,
        UserId userId,
        TenantRole tenantRole) {
}
