---
inclusion: always
---

# Tech stack

- Java 17, Spring Boot 3.5, Maven installed on the machine (`mvn`, no wrapper). Don't add a library
  that isn't in `pom.xml` without asking first.
- Database: SQLite through `spring-boot-starter-jdbc` and `JdbcTemplate`. No JPA,
  no Hibernate. The schema lives in `src/main/resources/schema.sql`, sample data in
  `data.sql`. Both run on every start, so write them to be re-runnable
  (`CREATE TABLE IF NOT EXISTS`, `INSERT OR IGNORE`).
- Money is `java.math.BigDecimal` with scale 2, everywhere. Never `double` or
  `float`. Store it in SQLite as TEXT (`toPlainString()`). Compare with
  `compareTo`, never `equals`.
- Time: inject a `java.time.Clock` bean and call `Instant.now(clock)`. Never call
  `Instant.now()` or `LocalDateTime.now()` without the clock. Dates shown to
  people use the `Asia/Jakarta` (WIB) zone.
- Request validation uses Bean Validation (`@Valid`, `@NotBlank`, `@Pattern`) on
  request records.
- Errors are RFC 9457 problem details (`ProblemDetail`) from one
  `@RestControllerAdvice`. A business rule error has an `errorCode` property, for
  example `INSUFFICIENT_BALANCE`. A validation error has an `errors` map of field
  to message.
- A write that touches more than one table runs in one `@Transactional` service
  method.
- Tests: JUnit 5, Mockito, AssertJ, `@WebMvcTest` with MockMvc. Use
  `@MockitoBean`, not the deprecated `@MockBean`. Run them with `mvn test`.
