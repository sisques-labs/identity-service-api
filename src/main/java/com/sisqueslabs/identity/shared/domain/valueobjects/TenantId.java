package com.sisqueslabs.identity.shared.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Cross-context identity value object shared by {@code tenants} and any aggregate/projection
 * that is owned by a tenant (e.g. Membership).
 */
public record TenantId(UUID value) {

    public TenantId {
        Objects.requireNonNull(value, "TenantId value must not be null");
    }

    public static TenantId newId() {
        return new TenantId(UUID.randomUUID());
    }

    public static TenantId of(String value) {
        return new TenantId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
