package com.sisqueslabs.identity.contexts.auth.application.queries.findaccountbyid;

import com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections.AccountView;
import com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections.AccountViewJpaRepository;
import java.util.Optional;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class FindAccountByIdHandler {

    private final AccountViewJpaRepository repository;

    public FindAccountByIdHandler(AccountViewJpaRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public Optional<AccountView> handle(FindAccountByIdQuery query) {
        return repository.findById(query.accountId().value());
    }
}
