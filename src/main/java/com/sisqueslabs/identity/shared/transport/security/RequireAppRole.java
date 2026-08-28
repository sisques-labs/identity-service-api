package com.sisqueslabs.identity.shared.transport.security;

import com.sisqueslabs.identity.contexts.auth.domain.enums.AppRole;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Opt-in, method-level app-role check (plan section 7) — unlike a path-based rule in {@code
 * SecurityConfig}, an unannotated endpoint is completely unaffected by this existing.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RequireAppRole {

    AppRole[] value();
}
