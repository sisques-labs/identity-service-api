package com.sisqueslabs.identity.contexts.tenants.domain.commands;

import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantName;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantSlug;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateTenantCommand(
        @TargetAggregateIdentifier TenantId tenantId,
        TenantName name,
        TenantSlug slug) {
}
