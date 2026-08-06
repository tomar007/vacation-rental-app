# Airbnb Clone — Vacation Rental Platform

A Spring Boot backend for a vacation-rental marketplace — property listings, search, bookings, and reviews — built as a deep-dive into real backend engineering concerns rather than a simple CRUD exercise.

Each major feature area was chosen to force real understanding of a specific problem: concurrency correctness, distributed caching, auditability, and layered authorization.

## Feature areas

### Booking conflict prevention
Two guests can't book the same property for overlapping dates, even if their requests arrive within milliseconds of each other.
- An application-level overlap check on booking creation (date-range overlap query).
- **Optimistic locking** (`@Version` on `Property`) as the actual concurrency safety net — if two transactions race past the overlap check simultaneously, only the first to commit succeeds; the second gets a clean `409 Conflict` and can retry.
- Booking creation runs inside a single `@Transactional` boundary, so a failure partway through never leaves a half-created booking behind.

### Authentication & authorization
- **JWT-based authentication** with custom claims (`userId`, `roles`) embedded in the token, verified via signature on every request.
- **Role-based access control** — `hasAuthority(...)` checks (both at the `SecurityFilterChain` level and via `@PreAuthorize`) restrict endpoints like property creation/deletion to `HOST`/`ADMIN` roles.
- **Resource-ownership authorization** — a distinct layer from role checks: a `GUEST` can cancel bookings, but only their own. Passing a role check doesn't automatically grant access to any given row.
- Passwords hashed with BCrypt; never stored or logged in plaintext.

### Search + distributed caching
- Dynamic, multi-filter property search (city, price range, guest capacity) via JPA Specifications.
- **Redis-backed caching** on search and single-entity lookups, with JSON serialization (`GenericJackson2JsonRedisSerializer`) so cached values are human-readable, not opaque binary blobs.
- Write-triggered cache eviction (`@CacheEvict`) keeps cached results consistent with the database on property create/update/delete.
- Caching deliberately **not** applied to booking reads — correctness matters more than speed there, and stale booking-availability data would undermine the concurrency guarantees built into the booking flow.

### Auditing
- **Hibernate Envers** on `Property` and `Booking`, tracking full entity-level revision history (every insert/update/delete), queryable via `AuditReader`.
- A **custom revision entity** (replacing Envers' default `REVINFO` table) records which authenticated user made each change, via a `RevisionListener` hooked into `SecurityContextHolder`.
- A dedicated history endpoint reconstructs a property's full change timeline — including revision type (ADD/MOD/DEL) — for dispute resolution.

## Tech stack

Java, Spring Boot, Spring Security, Spring Data JPA, Hibernate, MySQL, Redis, Hibernate Envers, JWT (`jjwt`)

## Project structure

```
src/main/java/com/airbnbclone/
  model/        — JPA entities (User, Property, Booking, Review, CustomRevisionEntity, enums)
  repository/   — Spring Data JPA interfaces, including Envers-aware queries
  service/      — business logic (booking conflict handling, caching, auditing)
  controller/   — REST endpoints
  dto/          — request/response objects
  exception/    — custom exceptions + centralized error handling
  config/       — Spring Security, JWT filter, and related configuration
```

## Running it locally

**Prerequisites:** JDK 17+, Maven, a running MySQL instance, a running Redis instance (`docker run -p 6379:6379 -d redis:7` is the fastest way).

1. Update `src/main/resources/application.properties` with your MySQL credentials and JWT secret.
2. `mvn spring-boot:run` (or run `AirbnbCloneApplication` directly from your IDE).
3. Register a user via `POST /api/users`, log in via `POST /api/auth/login` to get a JWT, then use `Authorization: Bearer <token>` for authenticated endpoints.

## What's not built yet

Being upfront about scope: payment processing (Stripe) and scheduled cleanup jobs for expired listings are planned but not yet implemented. Ownership-based authorization is currently applied to booking cancellation specifically; it hasn't been extended to every resource (e.g. any `HOST` can currently edit any property, not just their own) — a deliberate scope decision for this stage of the project, not an oversight.
