package com.sisqueslabs.identity.contexts.tenants.domain.aggregates;

import com.sisqueslabs.identity.contexts.tenants.domain.commands.CreateTenantCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.events.TenantCreatedEvent;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantName;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.TenantSlug;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TenantAggregateTest {

    private FixtureConfiguration<TenantAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TenantAggregate.class);
    }

    @Test
    void createsANewTenant() {
        TenantId tenantId = TenantId.newId();
        TenantName name = new TenantName("Acme Gardens");
        TenantSlug slug = new TenantSlug("acme-gardens");

        fixture.givenNoPriorActivity()
                .when(new CreateTenantCommand(tenantId, name, slug))
                .expectEvents(new TenantCreatedEvent(tenantId, name, slug));
    }
}
