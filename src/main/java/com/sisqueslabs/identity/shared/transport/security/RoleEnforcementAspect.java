package com.sisqueslabs.identity.shared.transport.security;

import com.sisqueslabs.identity.contexts.auth.domain.enums.AppRole;
import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import java.util.Arrays;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Enforces {@link RequireAppRole}/{@link RequireTenantRole} on annotated controller methods —
 * reuses Spring Security's own exception types ({@link AccessDeniedException} / {@link
 * InsufficientAuthenticationException}) rather than inventing new ones, so they're translated to
 * 403/401 the same way the framework already does for its own method security, without needing a
 * bespoke handler in {@code GlobalExceptionHandler} for these two cases specifically.
 */
@Aspect
@Component
public class RoleEnforcementAspect {

    @Before("@annotation(requireAppRole)")
    public void enforceAppRole(RequireAppRole requireAppRole) {
        AuthenticatedUser user = currentUserOrThrow();
        boolean allowed = Arrays.stream(requireAppRole.value())
                .map(AppRole::name)
                .anyMatch(role -> role.equals(user.appRole()));
        if (!allowed) {
            throw new AccessDeniedException("Insufficient app role");
        }
    }

    @Before("@annotation(requireTenantRole)")
    public void enforceTenantRole(RequireTenantRole requireTenantRole) {
        AuthenticatedUser user = currentUserOrThrow();
        if (user.tenantRole() == null) {
            throw new AccessDeniedException("No active tenant");
        }
        boolean allowed = Arrays.stream(requireTenantRole.value())
                .map(TenantRole::name)
                .anyMatch(role -> role.equals(user.tenantRole()));
        if (!allowed) {
            throw new AccessDeniedException("Insufficient tenant role");
        }
    }

    private AuthenticatedUser currentUserOrThrow() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new InsufficientAuthenticationException("Authentication required");
        }
        return user;
    }
}
