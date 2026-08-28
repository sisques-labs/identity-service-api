package com.sisqueslabs.identity.contexts.tenants.application.services;

import com.sisqueslabs.identity.contexts.tenants.domain.commands.AddMemberCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.commands.CreateTenantCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.MembershipId;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantName;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantSlug;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

/**
 * Orchestrates two separate aggregates (Tenant, Membership) sequentially — this lives at the
 * application layer, not inside either aggregate, because Axon aggregates can't create or
 * dispatch commands to a different aggregate directly (plan section 11: "alta de OWNER al crear
 * tenant" is application-level orchestration, not a domain command handler).
 *
 * <p>{@code @Lazy} on the gateway: see {@code AuthApplicationService}'s class doc — same
 * axon-spring-boot-starter internal circular dependency, same fix.
 */
@Service
public class TenantApplicationService {

    private final CommandGateway commandGateway;

    public TenantApplicationService(@Lazy CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    public TenantId createTenant(TenantName name, TenantSlug slug, UserId ownerId) {
        TenantId tenantId = TenantId.newId();
        commandGateway.sendAndWait(new CreateTenantCommand(tenantId, name, slug));
        commandGateway.sendAndWait(new AddMemberCommand(MembershipId.newId(), tenantId, ownerId, TenantRole.OWNER));
        return tenantId;
    }
}
