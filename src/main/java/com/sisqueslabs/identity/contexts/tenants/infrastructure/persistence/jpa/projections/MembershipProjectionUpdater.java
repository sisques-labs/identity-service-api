package com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections;

import com.sisqueslabs.identity.contexts.tenants.domain.events.MemberAddedEvent;
import java.time.Instant;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("membership-projection")
public class MembershipProjectionUpdater {

    private final MembershipViewJpaRepository repository;

    public MembershipProjectionUpdater(MembershipViewJpaRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(MemberAddedEvent event) {
        repository.save(new MembershipView(
                event.membershipId().value(),
                event.tenantId().value(),
                event.userId().value(),
                event.tenantRole().name(),
                Instant.now()));
    }
}
