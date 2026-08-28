package com.sisqueslabs.identity.contexts.auth.domain.aggregates;

import com.sisqueslabs.identity.contexts.auth.domain.commands.RegisterAccountCommand;
import com.sisqueslabs.identity.contexts.auth.domain.enums.AppRole;
import com.sisqueslabs.identity.contexts.auth.domain.events.AccountRegisteredEvent;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.HashedPassword;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * Credentials/identity aggregate: email + password hash + app-level role. Deliberately does not
 * hold profile data (name, avatar, ...) — that lives in the (future) {@code users} context, kept
 * separate because a person's profile is tenant-agnostic while auth owns JWT issuance.
 *
 * <p>Event-sourced (plan section 3): no JPA annotations here on purpose — this class's state is
 * rebuilt by replaying its event stream, not loaded from a row. The read-side projection
 * ({@code AccountView}, infrastructure layer) is a separate, JPA-annotated class.
 */
@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private UserId accountId;
    private Email email;
    private HashedPassword passwordHash;
    private AppRole appRole;

    protected AccountAggregate() {
        // required by Axon to instantiate the aggregate before replaying its event stream
    }

    @CommandHandler
    public AccountAggregate(RegisterAccountCommand command, PasswordEncoder passwordEncoder) {
        HashedPassword hashedPassword = new HashedPassword(passwordEncoder.encode(command.rawPassword()));
        apply(new AccountRegisteredEvent(command.accountId(), command.email(), hashedPassword, AppRole.USER));
    }

    @EventSourcingHandler
    public void on(AccountRegisteredEvent event) {
        this.accountId = event.accountId();
        this.email = event.email();
        this.passwordHash = event.passwordHash();
        this.appRole = event.appRole();
    }
}
