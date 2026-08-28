package com.sisqueslabs.identity.contexts.tenants.domain.valueobjects;

public record TenantName(String value) {

    public TenantName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Tenant name must not be blank");
        }
        value = value.trim();
        if (value.length() > 255) {
            throw new IllegalArgumentException("Tenant name must not exceed 255 characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
