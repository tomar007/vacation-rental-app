# Airbnb Clone — Learning Project (Phase 0/1 Skeleton)

This is a starting skeleton, not the finished project. It gives you:
- A running Spring Boot app (H2 in-memory DB, zero setup).
- Core domain entities: `User`, `Property`, `Booking`, `Review`.
- Full CRUD (create/read/list) for `User` and `Property`, wired through
  Controller → Service → Repository → Entity, with DTOs and a global
  error handler.

`Booking` and `Review` entities/repositories exist but don't have
services/controllers yet — that's your Phase 2 work (see roadmap below).

## Prerequisites

- JDK 17+ (`java -version` to check)
- Maven (or use your IDE's built-in Maven — IntelliJ/VS Code with Java
  extensions both handle this for you automatically)

## Running it

```bash
mvn spring-boot:run
```

Or just open the folder in IntelliJ IDEA / VS Code and run
`AirbnbCloneApplication.java` directly — that's usually the smoother path
as a beginner since the IDE handles the Maven build for you.

The app starts on **http://localhost:8080**.

You can browse the H2 database directly at **http://localhost:8080/h2-console**
— use JDBC URL `jdbc:h2:mem:airbnbclone`, username `sa`, no password.

## Trying it out

Create a host user:
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Alice Host","email":"[email protected]","password":"secret123","role":"HOST"}'
```

Create a property (use the `id` returned above as `hostId`):
```bash
curl -X POST http://localhost:8080/api/properties \
  -H "Content-Type: application/json" \
  -d '{"title":"Cozy Cabin","description":"Nice view","city":"Manali","country":"India","pricePerNight":1500.00,"maxGuests":4,"hostId":1}'
```

List properties (optionally filter by city):
```bash
curl http://localhost:8080/api/properties
curl "http://localhost:8080/api/properties?city=Manali"
```

You can also just import these into Postman/Insomnia if you prefer a UI
over curl.

## Project structure

```
src/main/java/com/airbnbclone/
  model/        - JPA entities (User, Property, Booking, Review, enums)
  repository/   - Spring Data JPA interfaces
  service/      - business logic
  controller/   - REST endpoints
  dto/          - request/response objects (never expose entities directly)
  exception/    - custom exceptions + global error handler
```

## Roadmap (build in this order)

- [x] **Phase 0/1** — skeleton + plain CRUD for User & Property (this repo)
- [ ] **Phase 2** — Booking creation with overlap checking, `@Transactional`,
      and optimistic locking (`Property.version` is already in place for this).
      This is the most important phase for learning real backend concepts.
- [ ] **Phase 3** — Search filters + caching (Caffeine first, Redis later)
- [ ] **Phase 4** — Auditing (Hibernate Envers) and/or structured logging (SLF4J)
- [ ] **Phase 5** — Stripe payments (test mode), BigDecimal precision, multi-currency
- [ ] **Phase 6** — `@Scheduled` cleanup job for expired listings
- [ ] **Extra mile** — S3 image uploads, i18n, GraphQL

## Notes / things intentionally left simple for now

- Passwords are stored in plain text. **Do not deploy this anywhere as-is.**
  Add Spring Security + `BCryptPasswordEncoder` before handling real data.
- No authentication/authorization yet — anyone can call any endpoint.
  Comes with Phase 2+ once the core flows work.
- `ddl-auto=update` auto-creates tables from your entities — fine for
  learning, but a real production app would use Flyway or Liquibase
  migrations instead.
- H2 is in-memory — your data disappears every restart. Switch to
  PostgreSQL (config already stubbed in `application.properties`) once
  you want persistence across restarts, or need to test with Envers/Redis.
