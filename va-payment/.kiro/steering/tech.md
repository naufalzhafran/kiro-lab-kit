---
inclusion: always
---

# Tech stack

Monorepo: `backend/` (Spring Boot API) and `frontend/` (Angular app).

## backend/

- Java 17, Spring Boot 3.5, Maven installed on the machine (`mvn`, no wrapper).
- SQLite through `spring-boot-starter-jdbc` and `JdbcTemplate`. No JPA. Schema in
  `src/main/resources/schema.sql`, sample data in `data.sql`; both run on every start.
- Money is `java.math.BigDecimal` with scale 2, stored as TEXT. Never `double`.
- Time: inject the `java.time.Clock` bean; never call `Instant.now()` without it.
- Errors are RFC 9457 problem details from `ApiExceptionHandler`.
- Tests: JUnit 5, Mockito, AssertJ. Run with `mvn test` in `backend/`.

## frontend/

- Angular 22, standalone components, signals, zoneless. Inline templates.
- HTTP through `core/va-api.service.ts`; the token is added by `core/auth.interceptor.ts`.
- `ng serve` proxies `/api` to `http://localhost:8080` (`proxy.conf.json`).
- Tests: Vitest through `ng test`.
