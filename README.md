# Backend Projects — Aditya Tomar

A collection of backend engineering projects built to go deep on specific, real-world concerns — concurrency correctness, distributed caching, auditability, and authentication/authorization — rather than just "another CRUD app."

Each project has its own detailed README with setup instructions and design notes. This top-level README is just a map.

---

## [`airbnb-clone/`](./airbnb-clone) — Vacation Rental Platform

A Spring Boot backend for a vacation-rental marketplace: property listings, search, bookings, and reviews.

**Focus areas:**
- **Concurrency correctness** — optimistic locking (`@Version`) and transaction boundaries to prevent double bookings under simultaneous requests
- **Authentication & authorization** — JWT-based auth with custom claims, role-based access control, and resource-ownership checks (e.g. only a booking's own guest can cancel it)
- **Distributed caching** — Redis-backed search caching with JSON serialization and write-triggered eviction
- **Auditability** — Hibernate Envers entity-level history with a custom revision entity tracking *who* changed *what*, queryable via a dedicated history API

**Stack:** Java, Spring Boot, Spring Security, Spring Data JPA, MySQL, Redis, Hibernate Envers

---

## [`taskpool/`](./taskpool) — Concurrent Job-Runner Service

An HTTP job-runner service built from raw JDK primitives — no framework — to work directly with Java's concurrency toolkit instead of having it abstracted away.

**Focus areas:**
- A bounded worker pool (`ExecutorService`) that queues and executes submitted work asynchronously
- Thread-safe, poll-based task status tracking (`ConcurrentHashMap`)
- Graceful shutdown — in-flight work completes before process exit, using JVM shutdown hooks and `awaitTermination`

**Stack:** Java (no framework), `java.util.concurrent`, `com.sun.net.httpserver`

---

## Why two different styles of project

`airbnb-clone` shows application-layer backend engineering — the shape of most real-world day-to-day work: persistence, auth, caching, business logic, all wired together in a framework.

`taskpool` intentionally strips the framework away to demonstrate the concurrency primitives most Spring Boot work quietly hides — thread pools, blocking queues, thread-safety, and shutdown semantics, built and reasoned about directly.

---

## Getting in touch

- GitHub: [github.com/tomar007](https://github.com/tomar007)
