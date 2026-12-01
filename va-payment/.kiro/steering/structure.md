---
inclusion: always
---

# Project structure

```
backend/src/main/java/com/labbank/va/
  api/          controllers, request and response records, ApiExceptionHandler
  service/      business logic: AuthService, VaService, CallbackService
  repository/   JdbcTemplate classes, one per table
  domain/       records and enums (Customer, VirtualAccount, VaStatus ...)
  config/       AuthFilter (Bearer token), WebConfig (CORS, filter), ClockConfig
frontend/src/app/
  core/         services, interceptor, guards, models, format helpers
  pages/        one component per screen (login, va-list, va-create, va-detail,
                bank-simulator, admin-search)
```

- Controllers call services only. Repositories only read and write.
- REST paths start with `/api/`. JSON field names are camelCase.
