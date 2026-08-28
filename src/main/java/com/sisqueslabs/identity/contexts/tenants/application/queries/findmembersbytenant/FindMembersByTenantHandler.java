package com.sisqueslabs.identity.contexts.tenants.application.queries.findmembersbytenant;

import com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections.MembershipView;
import com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections.MembershipViewJpaRepository;
import java.util.List;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/**
 * Filters explicitly by {@code tenantId} AND runs under the Hibernate {@code tenantFilter}
 * (activated by {@code TenantQueryFilterAspect} from {@code TenantContext}, not from this
 * query's own {@code tenantId}) — belt and suspenders (plan section 5): even if a caller's JWT
 * scopes them to a different tenant than the one named in the URL, the ambient filter still
 * intersects results down to their own tenant, so the explicit criterion alone isn't the only
 * thing standing between a request and another tenant's members.
 */
@Component
public class FindMembersByTenantHandler {

    private final MembershipViewJpaRepository repository;

    public FindMembersByTenantHandler(MembershipViewJpaRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<MembershipView> handle(FindMembersByTenantQuery query) {
        return repository.findByTenantId(query.tenantId().value());
    }
}
