package com.sisqueslabs.identity.shared.transport.security;

import com.sisqueslabs.identity.contexts.tenants.domain.enums.TenantRole;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Opt-in, method-level tenant-role check — see {@link RequireAppRole} for the app-role sibling. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RequireTenantRole {

    TenantRole[] value();
}
