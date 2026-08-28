package com.sisqueslabs.identity.contexts.auth.domain.commands;

import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Creation command: the caller assigns {@code accountId} upfront (client-generated identifier),
 * so it doubles as the target aggregate identifier for a brand-new {@code AccountAggregate}.
 *
 * <p>{@code rawPassword} is plaintext deliberately — hashing happens inside the aggregate's
 * {@code @CommandHandler}, via an injected {@code PasswordEncoder}, so the domain event
 * ({@code AccountRegisteredEvent}) only ever carries the hash.
 */
public record RegisterAccountCommand(
        @TargetAggregateIdentifier UserId accountId,
        Email email,
        String rawPassword) {
}
