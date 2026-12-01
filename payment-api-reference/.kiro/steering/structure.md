---
inclusion: always
---

# Project structure

Base package `com.labbank.payment`. One package per layer:

```
src/main/java/com/labbank/payment/
  api/          controllers, request and response records, the exception handler
  service/      business rules, exceptions, the Clock bean config
  repository/   JdbcTemplate classes, one per table, SQL only, no rules
  domain/       plain records and enums (Bill, Account, Payment, BillStatus ...)
src/main/resources/
  schema.sql    tables
  data.sql      sample data from docs/PRD.md section 6
src/test/java/com/labbank/payment/   same packages as main
```

- Controllers call services only, never a repository.
- Services hold every business rule. Repositories only read and write.
- Names: `XxxController`, `XxxService`, `XxxRepository`, `XxxRequest`,
  `XxxResponse`, `XxxException`.
- Request and response bodies are Java records. Domain objects are records too.
- One public class per file. No Lombok.
- REST paths start with `/api/`. JSON field names are camelCase.
- Every business rule in the code has a comment with its PRD id, for example
  `// PR-6`, so a test and a reviewer can find it.
