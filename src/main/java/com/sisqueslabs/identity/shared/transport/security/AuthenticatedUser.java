package com.sisqueslabs.identity.shared.transport.security;

import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;

/**
 * The authenticated principal, built by {@link JwtAuthenticationFilter} from the access token's
 * claims. {@code tenantId}/{@code tenantRole} are nullable — a token issued before the account
 * had any tenant membership carries neither (plan section 6).
 */
public record AuthenticatedUser(UserId userId, String email, String appRole, TenantId tenantId, String tenantRole) {
}
