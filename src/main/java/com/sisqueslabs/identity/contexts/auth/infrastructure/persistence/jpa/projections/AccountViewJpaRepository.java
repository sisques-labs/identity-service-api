package com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountViewJpaRepository extends JpaRepository<AccountView, UUID> {
}
