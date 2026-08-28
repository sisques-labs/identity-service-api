package com.sisqueslabs.identity.contexts.tenants.infrastructure.persistence.jpa.projections;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipViewJpaRepository extends JpaRepository<MembershipView, UUID> {
}
