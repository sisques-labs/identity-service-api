package com.sisqueslabs.identity.shared.transport.security;

import com.sisqueslabs.identity.shared.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.lang.NonNull;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Populates {@link TenantContext} from the authenticated principal's tenant claim, after {@link
 * JwtAuthenticationFilter} has run. Always clears it in {@code finally} — servlet containers
 * reuse request-handling threads across requests, so a leaked value here would leak into an
 * unrelated later request on the same thread.
 *
 * <p>No-op (context stays empty) when there's no authenticated principal, or the principal has
 * no active tenant — endpoints that don't need tenant scoping are unaffected.
 */
@Component
public class TenantResolutionFilter extends OncePerRequestFilter {

    private final TenantContext tenantContext;

    public TenantResolutionFilter(TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        try {
            currentUser().map(AuthenticatedUser::tenantId).ifPresent(tenantContext::set);
            filterChain.doFilter(request, response);
        } finally {
            tenantContext.clear();
        }
    }

    private static Optional<AuthenticatedUser> currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }
}
