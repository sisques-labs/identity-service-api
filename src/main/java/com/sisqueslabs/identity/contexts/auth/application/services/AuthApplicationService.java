package com.sisqueslabs.identity.contexts.auth.application.services;

import com.sisqueslabs.identity.contexts.auth.application.queries.findaccountbyemail.FindAccountByEmailQuery;
import com.sisqueslabs.identity.contexts.auth.application.queries.findaccountbyid.FindAccountByIdQuery;
import com.sisqueslabs.identity.contexts.auth.domain.commands.RegisterAccountCommand;
import com.sisqueslabs.identity.contexts.auth.domain.exceptions.AccountAlreadyExistsException;
import com.sisqueslabs.identity.contexts.auth.domain.exceptions.InvalidCredentialsException;
import com.sisqueslabs.identity.contexts.auth.domain.ports.TenantMembershipPort;
import com.sisqueslabs.identity.contexts.auth.domain.ports.TenantMembershipView;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.Email;
import com.sisqueslabs.identity.contexts.auth.domain.valueobjects.HashedPassword;
import com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections.AccountView;
import com.sisqueslabs.identity.contexts.auth.infrastructure.security.AccessTokenClaims;
import com.sisqueslabs.identity.contexts.auth.infrastructure.security.JwtService;
import com.sisqueslabs.identity.contexts.auth.infrastructure.security.RefreshTokenStore;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import java.util.Optional;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Login/refresh are deliberately plain application services, not Axon commands (plan section 11)
 * — they don't mutate any aggregate this milestone needs, they just read projections and issue
 * tokens. Registration dispatches a real command but still needs application-layer orchestration
 * (the query-time uniqueness pre-check) around it, so it lives here too rather than directly in
 * the controller.
 *
 * <p>{@code @Lazy} on the two gateways: without it, this bean's eager construction during context
 * refresh is enough to trip a circular dependency internal to axon-spring-boot-starter itself
 * (between its {@code commandBus} and {@code springAxonConfiguration} beans) — confirmed
 * empirically (fails without, works with); nothing of this class's own is actually circular.
 */
@Service
public class AuthApplicationService {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenStore refreshTokenStore;
    private final TenantMembershipPort tenantMembershipPort;

    public AuthApplicationService(
            @Lazy CommandGateway commandGateway,
            @Lazy QueryGateway queryGateway,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenStore refreshTokenStore,
            TenantMembershipPort tenantMembershipPort) {
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenStore = refreshTokenStore;
        this.tenantMembershipPort = tenantMembershipPort;
    }

    public record AuthResult(String accessToken, String refreshToken) {
    }

    public UserId register(Email email, String rawPassword) {
        if (findAccountByEmail(email).isPresent()) {
            throw new AccountAlreadyExistsException(email.value());
        }

        UserId accountId = UserId.newId();
        HashedPassword hashedPassword = new HashedPassword(passwordEncoder.encode(rawPassword));
        commandGateway.sendAndWait(new RegisterAccountCommand(accountId, email, hashedPassword));
        return accountId;
    }

    /**
     * Succeeds even when the account has no tenant membership yet (e.g. right after
     * registration, before creating a first tenant) — the resulting token just omits the tenant
     * claims (plan section 6). Re-authenticating after joining/creating a tenant is how the
     * caller picks that up; there's no separate switch-tenant flow in this milestone.
     */
    public AuthResult login(Email email, String rawPassword) {
        AccountView account = findAccountByEmail(email).orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(rawPassword, account.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return issueTokensFor(account);
    }

    public AuthResult refresh(String rawRefreshToken) {
        RefreshTokenStore.RotatedRefreshToken rotated = refreshTokenStore.rotate(rawRefreshToken)
                .orElseThrow(InvalidCredentialsException::new);

        AccountView account = queryGateway
                .query(new FindAccountByIdQuery(new UserId(rotated.userId())), ResponseTypes.optionalInstanceOf(AccountView.class))
                .join()
                .orElseThrow(InvalidCredentialsException::new);

        // re-fetched (not reused from the rotated token) so a role change since the last login is
        // reflected in the reissued access token
        Optional<TenantMembershipView> membership = tenantMembershipPort.findPrimaryMembership(new UserId(account.getId()));
        String accessToken = jwtService.issueAccessToken(claimsFor(account, membership));
        return new AuthResult(accessToken, rotated.next().rawToken());
    }

    private AuthResult issueTokensFor(AccountView account) {
        Optional<TenantMembershipView> membership = tenantMembershipPort.findPrimaryMembership(new UserId(account.getId()));
        String accessToken = jwtService.issueAccessToken(claimsFor(account, membership));
        // a refresh token needs a tenant (refresh_tokens.tenant_id is NOT NULL) — a tenant-less
        // login just doesn't get one; there's nothing meaningful to keep a long-lived session for
        // yet at that point
        String refreshToken = membership
                .map(m -> refreshTokenStore.issue(account.getId(), m.tenantId().value()).rawToken())
                .orElse(null);
        return new AuthResult(accessToken, refreshToken);
    }

    private Optional<AccountView> findAccountByEmail(Email email) {
        return queryGateway
                .query(new FindAccountByEmailQuery(email), ResponseTypes.optionalInstanceOf(AccountView.class))
                .join();
    }

    private static AccessTokenClaims claimsFor(AccountView account, Optional<TenantMembershipView> membership) {
        return new AccessTokenClaims(
                account.getId(),
                account.getEmail(),
                account.getAppRole(),
                membership.map(m -> m.tenantId().value()).orElse(null),
                membership.map(TenantMembershipView::tenantRole).orElse(null));
    }
}
