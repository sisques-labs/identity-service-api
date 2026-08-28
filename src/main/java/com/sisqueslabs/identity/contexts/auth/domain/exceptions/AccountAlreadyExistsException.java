package com.sisqueslabs.identity.contexts.auth.domain.exceptions;

/**
 * Thrown by the query-time uniqueness pre-check before dispatching {@code
 * RegisterAccountCommand} (plan section 11) — not an aggregate-internal invariant, since two
 * concurrent registrations with the same email create two different, unrelated aggregate ids;
 * the DB unique constraint on {@code accounts_view.email} is the real safety net.
 */
public class AccountAlreadyExistsException extends RuntimeException {

    public AccountAlreadyExistsException(String email) {
        super("An account already exists for email: " + email);
    }
}
