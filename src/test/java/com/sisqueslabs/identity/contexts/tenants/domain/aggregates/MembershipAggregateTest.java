package com.sisqueslabs.identity.contexts.tenants.domain.aggregates;

import com.sisqueslabs.identity.contexts.tenants.domain.commands.AddMemberCommand;
import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import com.sisqueslabs.identity.contexts.tenants.domain.events.MemberAddedEvent;
import com.sisqueslabs.identity.contexts.tenants.domain.valueobjects.MembershipId;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MembershipAggregateTest {

    private FixtureConfiguration<MembershipAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(MembershipAggregate.class);
    }

    @Test
    void addsAMemberWithTheGivenTenantRole() {
        MembershipId membershipId = MembershipId.newId();
        TenantId tenantId = TenantId.newId();
        UserId userId = UserId.newId();

        fixture.givenNoPriorActivity()
                .when(new AddMemberCommand(membershipId, tenantId, userId, TenantRole.OWNER))
                .expectEvents(new MemberAddedEvent(membershipId, tenantId, userId, TenantRole.OWNER));
    }
}
