package com.sisqueslabs.identity.contexts.tenants.domain.valueobjects;

import java.util.regex.Pattern;

/** URL-safe tenant identifier (lowercase, digits, hyphens), unique per {@code tenants_view}. */
public record TenantSlug(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");

    public TenantSlug {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Tenant slug must not be blank");
        }
        value = value.trim().toLowerCase();
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid tenant slug format: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
