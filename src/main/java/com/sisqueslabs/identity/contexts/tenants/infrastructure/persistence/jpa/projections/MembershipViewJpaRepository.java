package com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipViewJpaRepository extends JpaRepository<MembershipView, UUID> {

    List<MembershipView> findByTenantId(UUID tenantId);

    /**
     * MVP simplification: a user can belong to several tenants, but there's no tenant-switching
     * flow yet (plan section 5) — login just picks one. "First by creation order" is an arbitrary
     * but deterministic choice, good enough until that flow exists.
     */
    Optional<MembershipView> findFirstByUserIdOrderByCreatedAtAsc(UUID userId);
}
