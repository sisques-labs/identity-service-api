package com.sisqueslabs.identity.contexts.auth.domain.exceptions;

/** Deliberately the same exception/message for "no such account", "wrong password", and "bad
 * or expired refresh token" — distinguishing them in the response would let a caller enumerate
 * valid emails. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid credentials");
    }
}
