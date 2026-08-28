package com.sisqueslabs.identity.contexts.auth.domain.commands;

import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.HashedPassword;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Creation command: the caller assigns {@code accountId} upfront (client-generated identifier),
 * so it doubles as the target aggregate identifier for a brand-new {@code AccountAggregate}.
 *
 * <p>Carries an already-{@link HashedPassword}, not plaintext. Hashing (bcrypt, via Spring
 * Security's {@code PasswordEncoder}) happens where the command is built — the transport/
 * application layer, where {@code PasswordEncoder} is an ordinary injectable bean — not inside
 * the aggregate: Axon's {@code @CommandHandler} parameter resolution only resolves the command
 * payload and a handful of message-related types (e.g. {@code EventMessage}), not arbitrary
 * Spring beans, so the aggregate constructor can only depend on what the command itself carries.
 */
public record RegisterAccountCommand(
        @TargetAggregateIdentifier UserId accountId,
        Email email,
        HashedPassword hashedPassword) {
}
