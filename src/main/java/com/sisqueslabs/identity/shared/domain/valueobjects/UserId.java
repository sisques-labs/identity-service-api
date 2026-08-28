package com.sisqueslabs.identity.shared.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Cross-context identity value object. Lives in the shared kernel (not inside a single
 * bounded context) because both {@code auth} and {@code users} reference the same UserId.
 */
public record UserId(UUID value) {

    public UserId {
        Objects.requireNonNull(value, "UserId value must not be null");
    }

    public static UserId newId() {
        return new UserId(UUID.randomUUID());
    }

    public static UserId of(String value) {
        return new UserId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
