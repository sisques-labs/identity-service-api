package com.sisqueslabs.identity.shared.transport.security;

import com.sisqueslabs.identity.contexts.auth.infrastructure.security.AccessTokenClaims;
import com.sisqueslabs.identity.contexts.auth.infrastructure.security.JwtService;
import com.sisqueslabs.identity.shared.domain.valueobjects.TenantId;
import com.sisqueslabs.identity.shared.domain.valueobjects.UserId;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Validates the {@code Authorization: Bearer <token>} header (if present) and populates the
 * {@code SecurityContext} with an {@link AuthenticatedUser}. Runs before {@link
 * TenantResolutionFilter}, which reads {@code AuthenticatedUser.tenantId()} from here.
 *
 * <p>No token, or an invalid one, is not itself an error here — it just leaves the request
 * unauthenticated; {@code SecurityConfig}'s {@code authenticated()} rule (or its absence, for
 * public endpoints) decides what happens next.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        extractBearerToken(request)
                .flatMap(jwtService::parseAccessToken)
                .ifPresent(this::authenticate);

        filterChain.doFilter(request, response);
    }

    private void authenticate(AccessTokenClaims claims) {
        AuthenticatedUser principal = new AuthenticatedUser(
                new UserId(claims.userId()),
                claims.email(),
                claims.appRole(),
                claims.tenantId() == null ? null : new TenantId(claims.tenantId()),
                claims.tenantRole());

        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + claims.appRole()));
        var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private static Optional<String> extractBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return Optional.empty();
        }
        return Optional.of(header.substring("Bearer ".length()));
    }
}
