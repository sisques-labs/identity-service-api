package com.sisqueslabs.identity.contexts.auth.domain.ports;

import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import java.util.Optional;

/**
 * What {@code auth} needs to know about {@code tenants} at login time (which tenant to scope the
 * access token to, and with what role) — without depending on tenants' domain/infrastructure
 * types directly. Implemented in {@code tenants}' infrastructure layer (equivalent Java of
 * gardenia's {@code infrastructure/adapters/user-provisioning.adapter.ts}), enforced by the
 * ArchUnit rule that contexts only talk to each other through {@code domain.ports}.
 */
public interface TenantMembershipPort {

    Optional<TenantMembershipView> findPrimaryMembership(UserId userId);
}
