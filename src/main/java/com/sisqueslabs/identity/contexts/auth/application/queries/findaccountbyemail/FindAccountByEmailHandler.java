package com.sisqueslabs.identity.contexts.auth.application.queries.findaccountbyemail;

import com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections.AccountView;
import com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections.AccountViewJpaRepository;
import java.util.Optional;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/**
 * Injects the read repository (JPA projection) directly, per plan section 3 — no separate
 * read-model port for this simple a lookup. Used for both the login flow and the pre-registration
 * uniqueness check (application/transport layer, not modelled as an aggregate-level invariant:
 * see plan section 11 on why uniqueness is a query-time check, not enforced inside the aggregate).
 */
@Component
public class FindAccountByEmailHandler {

    private final AccountViewJpaRepository repository;

    public FindAccountByEmailHandler(AccountViewJpaRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public Optional<AccountView> handle(FindAccountByEmailQuery query) {
        return repository.findByEmail(query.email().value());
    }
}
