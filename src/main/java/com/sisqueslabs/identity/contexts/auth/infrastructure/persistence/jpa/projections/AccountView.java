package com.sisqueslabs.identity.contexts.auth.infrastructure.persistence.jpa.projections;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Read-side projection of {@code AccountAggregate}, populated by {@link AccountProjectionUpdater}.
 * Deliberately NOT tenant-scoped (no Hibernate {@code @Filter}) — a person's account is not owned
 * by a single tenant (plan section 5).
 */
@Entity
@Table(name = "accounts_view")
public class AccountView {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "app_role", nullable = false)
    private String appRole;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AccountView() {
        // required by JPA
    }

    public AccountView(UUID id, String email, String passwordHash, String appRole, Instant createdAt) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.appRole = appRole;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getAppRole() {
        return appRole;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
