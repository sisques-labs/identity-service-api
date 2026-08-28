# identity-service-api

Identity microservice: multitenant, RBAC, DDD/CQRS with [Axon Framework](https://www.axoniq.io/products/axon-framework) and event distribution via Kafka. Java 21, Spring Boot 3, Maven.

See PRs [#1](https://github.com/sisques-labs/identity-service-api/pull/1)–[#5](https://github.com/sisques-labs/identity-service-api/pull/5) for the architecture write-up (event-sourced aggregates, JPA read projections, Hibernate multitenancy filter, Kafka distribution, JWT/refresh tokens) and the design decisions behind it.

## Prerequisites

- Java 21, Maven
- Docker, with the shared `local-dev-stack` (postgres, kafka, ...) already running — this repo does not run its own postgres/kafka, it reuses that stack. If you don't have it, point `application.yml`'s datasource/`axon.kafka.bootstrap-servers` at your own Postgres/Kafka instead.
- A one-time `identity` database on that Postgres:
  ```
  docker exec local-dev-stack-postgres psql -U devuser -d postgres -c "CREATE DATABASE identity;"
  ```

## Running locally

```
docker compose up -d   # provisions the Kafka topics this service publishes to
mvn spring-boot:run    # http://localhost:8090 — Flyway migrates on startup
```

## Testing

```
mvn test
```

`IdentityServiceIntegrationTest` uses Testcontainers (real Postgres + Kafka) and needs a working Docker socket for the JVM's Docker client — separate from the `docker` CLI working. If it fails with "Could not find a valid Docker environment" despite `docker ps` working fine, that's a local Testcontainers/Docker Desktop compatibility issue (seen with Docker Desktop server API 1.55 / testcontainers 1.20.2), not a bug in the test; it's expected to work on a standard CI Docker setup (e.g. GitHub Actions).

## Example flow

```
POST /auth/register   {"email": "...", "password": "..."}
POST /auth/login      {"email": "...", "password": "..."}   # no tenant yet -> refreshToken: null
POST /tenants          (Authorization: Bearer <accessToken>) {"name": "...", "slug": "..."}
POST /auth/login      (again -> access token now carries tenant_id/tenant_role, refreshToken populated)
GET  /tenants/{id}/members  (Authorization: Bearer <accessToken>)
POST /auth/refresh    {"refreshToken": "..."}
```
