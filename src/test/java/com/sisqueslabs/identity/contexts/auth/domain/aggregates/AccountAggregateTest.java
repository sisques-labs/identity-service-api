package com.sisqueslabs.identity.contexts.auth.domain.aggregates;

import com.sisqueslabs.identity.contexts.auth.domain.commands.RegisterAccountCommand;
import com.sisqueslabs.identity.contexts.auth.domain.enums.AppRole;
import com.sisqueslabs.identity.contexts.auth.domain.events.AccountRegisteredEvent;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.HashedPassword;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Given/when/then in-memory tests (axon-test), no database or Spring context involved. Hashing
 * itself isn't exercised here — the command already carries a {@link HashedPassword} (see its
 * class doc for why hashing happens before the command is built, not inside the aggregate).
 */
class AccountAggregateTest {

    private FixtureConfiguration<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void registersANewAccountWithDefaultUserRole() {
        UserId accountId = UserId.newId();
        Email email = new Email("ada@example.com");
        HashedPassword hashedPassword = new HashedPassword("bcrypt-hash-of-s3cret");

        fixture.givenNoPriorActivity()
                .when(new RegisterAccountCommand(accountId, email, hashedPassword))
                .expectEvents(new AccountRegisteredEvent(accountId, email, hashedPassword, AppRole.USER));
    }
}
