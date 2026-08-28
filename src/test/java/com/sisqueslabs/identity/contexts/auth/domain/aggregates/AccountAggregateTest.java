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
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Given/when/then in-memory tests (axon-test), no database or Spring context involved — the
 * fixture registers a deterministic stand-in {@link PasswordEncoder} as an injectable resource
 * so the resulting event can be asserted with plain equality instead of a hash-tolerant matcher.
 */
class AccountAggregateTest {

    private static final PasswordEncoder TEST_ENCODER = new PasswordEncoder() {
        @Override
        public String encode(CharSequence rawPassword) {
            return "hashed:" + rawPassword;
        }

        @Override
        public boolean matches(CharSequence rawPassword, String encodedPassword) {
            return encode(rawPassword).equals(encodedPassword);
        }
    };

    private FixtureConfiguration<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
        fixture.registerInjectableResource(TEST_ENCODER);
    }

    @Test
    void registersANewAccountWithDefaultUserRole() {
        UserId accountId = UserId.newId();
        Email email = new Email("ada@example.com");

        fixture.givenNoPriorActivity()
                .when(new RegisterAccountCommand(accountId, email, "s3cret"))
                .expectEvents(new AccountRegisteredEvent(
                        accountId, email, new HashedPassword("hashed:s3cret"), AppRole.USER));
    }
}
