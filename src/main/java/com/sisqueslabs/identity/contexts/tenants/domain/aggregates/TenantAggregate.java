package com.sisqueslabs.identity.contexts.tenants.domain.aggregates;

import com.sisqueslabs.identity.contexts.tenants.domain.commands.CreateTenantCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.events.TenantCreatedEvent;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantName;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantSlug;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * The organization itself. Deliberately does NOT hold its members — {@code MembershipAggregate}
 * is its own aggregate (plan section 5/8) so that adding/removing a member never has to load or
 * replay the (potentially long) event stream of the tenant it belongs to.
 */
@Aggregate
public class TenantAggregate {

    @AggregateIdentifier
    private TenantId tenantId;
    private TenantName name;
    private TenantSlug slug;

    protected TenantAggregate() {
    }

    @CommandHandler
    public TenantAggregate(CreateTenantCommand command) {
        apply(new TenantCreatedEvent(command.tenantId(), command.name(), command.slug()));
    }

    @EventSourcingHandler
    public void on(TenantCreatedEvent event) {
        this.tenantId = event.tenantId();
        this.name = event.name();
        this.slug = event.slug();
    }
}
