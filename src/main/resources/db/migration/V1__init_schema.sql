-- Application schema: read-side projections + refresh tokens.
-- The event-sourcing schema (domain_event_entry, snapshot_event_entry, token_entry) lives in
-- Axon Server, not Postgres — see plan section 1 for the Event Store vs. Kafka rationale.

CREATE TABLE accounts_view (
    id            UUID PRIMARY KEY,
    email         VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    app_role      VARCHAR(32)  NOT NULL DEFAULT 'user',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_accounts_view_email UNIQUE (email)
);

CREATE TABLE users_view (
    id           UUID PRIMARY KEY, -- same id as accounts_view.id (shared UserId)
    display_name VARCHAR(255),
    avatar_url   VARCHAR(1024),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE tenants_view (
    id         UUID PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    slug       VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_tenants_view_slug UNIQUE (slug)
);

-- Tenant-owned projection: this is the one that carries tenant_id and gets Hibernate's
-- @Filter applied on the read side. accounts_view/users_view are deliberately NOT
-- tenant-scoped — a person can belong to several tenants with a single account/profile.
CREATE TABLE memberships_view (
    id          UUID PRIMARY KEY,
    tenant_id   UUID         NOT NULL,
    user_id     UUID         NOT NULL,
    tenant_role VARCHAR(32)  NOT NULL,
    status      VARCHAR(32)  NOT NULL DEFAULT 'active',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_memberships_view_tenant_user UNIQUE (tenant_id, user_id)
);

CREATE INDEX idx_memberships_view_tenant_id ON memberships_view (tenant_id);
CREATE INDEX idx_memberships_view_user_id ON memberships_view (user_id);

CREATE TABLE refresh_tokens (
    id          UUID PRIMARY KEY,
    user_id     UUID         NOT NULL,
    tenant_id   UUID         NOT NULL,
    token_hash  VARCHAR(64)  NOT NULL, -- SHA-256 hex digest of the opaque refresh token
    expires_at  TIMESTAMPTZ  NOT NULL,
    revoked_at  TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_refresh_tokens_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
