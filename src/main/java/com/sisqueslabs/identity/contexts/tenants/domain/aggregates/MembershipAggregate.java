package com.sisqueslabs.identity.contexts.tenants.domain.aggregates;

import com.sisqueslabs.identity.contexts.tenants.domain.commands.AddMemberCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import com.sisqueslabs.identity.contexts.tenants.domain.events.MemberAddedEvent;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.MembershipId;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * A user's membership in one tenant, with the role that membership carries there ({@code
 * TenantRole}). Its own aggregate rather than nested inside {@code TenantAggregate} — see the
 * class comment there for why.
 */
@Aggregate
public class MembershipAggregate {

    @AggregateIdentifier
    private MembershipId membershipId;
    private TenantId tenantId;
    private UserId userId;
    private TenantRole tenantRole;

    protected MembershipAggregate() {
    }

    @CommandHandler
    public MembershipAggregate(AddMemberCommand command) {
        apply(new MemberAddedEvent(command.membershipId(), command.tenantId(), command.userId(), command.tenantRole()));
    }

    @EventSourcingHandler
    public void on(MemberAddedEvent event) {
        this.membershipId = event.membershipId();
        this.tenantId = event.tenantId();
        this.userId = event.userId();
        this.tenantRole = event.tenantRole();
    }
}
