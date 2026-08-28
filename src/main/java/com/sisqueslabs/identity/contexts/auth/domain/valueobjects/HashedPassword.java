package com.sisqueslabs.identity.contexts.auth.domain.valueobjects;

/**
 * Wraps an already-hashed password. Hashing itself is a technical concern (bcrypt via Spring
 * Security's {@code PasswordEncoder}, injected into the aggregate's command handler) — this VO
 * only guarantees a hash is never blank, never the raw password.
 */
public record HashedPassword(String value) {

    public HashedPassword {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Hashed password must not be blank");
        }
    }

    @Override
    public String toString() {
        return "HashedPassword[REDACTED]";
    }
}
