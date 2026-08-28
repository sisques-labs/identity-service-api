package com.sisqueslabs.identity.contexts.tenants.infrastructure.adapters;

import com.sisqueslabs.identity.contexts.auth.domain.ports.TenantMembershipPort;
import com.sisqueslabs.identity.contexts.auth.domain.ports.TenantMembershipView;
import com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections.MembershipViewJpaRepository;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class TenantMembershipPortAdapter implements TenantMembershipPort {

    private final MembershipViewJpaRepository repository;

    public TenantMembershipPortAdapter(MembershipViewJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<TenantMembershipView> findPrimaryMembership(UserId userId) {
        return repository.findFirstByUserIdOrderByCreatedAtAsc(userId.value())
                .map(membership -> new TenantMembershipView(
                        new TenantId(membership.getTenantId()), membership.getTenantRole()));
    }
}
