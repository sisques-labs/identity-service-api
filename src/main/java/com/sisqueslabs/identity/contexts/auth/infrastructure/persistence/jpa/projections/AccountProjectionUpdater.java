package com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections;

import com.sisqueslabs.identity.contexts.auth.domain.events.AccountRegisteredEvent;
import java.time.Instant;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Keeps {@link AccountView} in sync with {@code AccountAggregate}'s event stream. Runs in the
 * "account-projection" processing group, configured as {@code subscribing} (application.yml) so
 * this projection is updated synchronously, in the same unit of work as the command — no
 * eventual-consistency window between registering and being able to look the account up (plan
 * section 3).
 */
@Component
@ProcessingGroup("account-projection")
public class AccountProjectionUpdater {

    private final AccountViewJpaRepository repository;

    public AccountProjectionUpdater(AccountViewJpaRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(AccountRegisteredEvent event) {
        repository.save(new AccountView(
                event.accountId().value(),
                event.email().value(),
                event.passwordHash().value(),
                event.appRole().name(),
                Instant.now()));
    }
}
