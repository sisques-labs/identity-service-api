package com.sisqueslabs.identity.contexts.tenants.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

/**
 * Identity of a {@code MembershipAggregate}. Context-local (unlike {@code UserId}/{@code
 * TenantId} in the shared kernel) — no other bounded context needs to reference a membership
 * by id.
 */
public record MembershipId(UUID value) {

    public MembershipId {
        Objects.requireNonNull(value, "MembershipId value must not be null");
    }

    public static MembershipId newId() {
        return new MembershipId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
