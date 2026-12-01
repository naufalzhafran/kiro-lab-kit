# Design Document

## Overview

Two endpoints on one Spring Boot service: `POST /api/payments/inquiry` and
`POST /api/payments/pay`. Every business rule lives in `PaymentService`. The
controller only validates the request shape and maps results to HTTP. Data is in
SQLite, read and written with `JdbcTemplate`. Follows `.kiro/steering/tech.md`
and `structure.md`.

## Architecture

```
HTTP ─▶ PaymentController ─▶ PaymentService ─▶ BillRepository     ─▶ SQLite
        (api/)               (service/)       AccountRepository
        @Valid, status codes  PR-2 … PR-9      InquiryRepository
                              Clock            PaymentRepository
```

## Components and Interfaces

| Class | Package | Job |
|---|---|---|
| `PaymentController` | api | Two POST endpoints, `@Valid` request records, 200 / 201 |
| `InquiryRequest`, `PayRequest` | api | Request records with Bean Validation (PR-1) |
| `InquiryResponse`, `PaymentResponse` | api | Response records |
| `ApiExceptionHandler` | api | Maps exceptions to problem details (see Error Handling) |
| `PaymentService` | service | `inquire(billNumber)` and `@Transactional pay(inquiryId, sourceAccount)` |
| `NotFoundException`, `BusinessRuleException` | service | Carry an `errorCode` |
| `ClockConfig` | service | `Clock.systemUTC()` bean |
| `BillRepository` | repository | `findByNumber`, `markPaid` (only UNPAID → PAID, returns false otherwise) |
| `AccountRepository` | repository | `findByNumber`, `updateBalance` |
| `InquiryRepository` | repository | `insert`, `findById` |
| `PaymentRepository` | repository | `insert` |

### API

```json
// POST /api/payments/inquiry  →  200
{ "billNumber": "512345678901" }
{ "inquiryId": "fbe2…", "billNumber": "512345678901", "biller": "PLN",
  "customerName": "Andi Pratama", "amount": 350000.00, "adminFee": 2500.00,
  "total": 352500.00, "expiresAt": "2026-11-27T03:15:00Z" }

// POST /api/payments/pay  →  201
{ "inquiryId": "fbe2…", "sourceAccount": "1000000001" }
{ "referenceNumber": "PAY20261127-A82D8FA4", "billNumber": "512345678901",
  "sourceAccount": "1000000001", "total": 352500.00, "balanceAfter": 1147500.00,
  "paidAt": "2026-11-27T03:05:00Z" }
```

### Order of checks in `pay`

1. Inquiry exists (404 `INQUIRY_NOT_FOUND`)
2. Not expired: `now.isAfter(expiresAt)` is false (422 `INQUIRY_EXPIRED`)
3. Bill not PAID (422 `BILL_ALREADY_PAID`)
4. Total ≤ 10,000,000.00 (422 `LIMIT_EXCEEDED`)
5. Account exists (404 `ACCOUNT_NOT_FOUND`)
6. Balance ≥ total (422 `INSUFFICIENT_BALANCE`)
7. Debit, `markPaid` (false → 422 `BILL_ALREADY_PAID`, rolls back), insert payment

## Data Models

```sql
accounts  (account_number PK, owner_name, balance TEXT)
bills     (bill_number PK, biller, customer_name, amount TEXT, status UNPAID|PAID)
inquiries (inquiry_id PK, bill_number, biller, customer_name, amount, admin_fee,
           total, created_at, expires_at)
payments  (id PK, reference_number UNIQUE, inquiry_id UNIQUE, bill_number UNIQUE,
           source_account, total, paid_at)
```

Money is TEXT from `BigDecimal.toPlainString()`. Times are ISO-8601 UTC. The
UNIQUE `bill_number` on `payments` is a second guard for PR-8.

## Error Handling

All errors are RFC 9457 problem details.

| Situation | Exception | HTTP | `errorCode` |
|---|---|---|---|
| Field fails validation | `MethodArgumentNotValidException` | 400, `errors: {field: message}` | none |
| Body isn't valid JSON | `HttpMessageNotReadableException` | 400 | none |
| Bill not found (PR-2) | `NotFoundException` | 404 | `BILL_NOT_FOUND` |
| Inquiry not found | `NotFoundException` | 404 | `INQUIRY_NOT_FOUND` |
| Account not found | `NotFoundException` | 404 | `ACCOUNT_NOT_FOUND` |
| Bill already paid (PR-3, PR-8) | `BusinessRuleException` | 422 | `BILL_ALREADY_PAID` |
| Inquiry older than 15 minutes (PR-5) | `BusinessRuleException` | 422 | `INQUIRY_EXPIRED` |
| Total above 10,000,000.00 (PR-7) | `BusinessRuleException` | 422 | `LIMIT_EXCEEDED` |
| Balance below total (PR-6) | `BusinessRuleException` | 422 | `INSUFFICIENT_BALANCE` |

## Testing Strategy

| Level | Class under test | Tools | Real or fake |
|---|---|---|---|
| Service unit | `PaymentService` | JUnit 5, Mockito, AssertJ | Mock all four repositories, `Clock.fixed(...)` |
| Controller slice | `PaymentController` + `ApiExceptionHandler` | `@WebMvcTest`, MockMvc | `@MockitoBean PaymentService` |
| Repository | the four repositories | `@JdbcTest` | Real SQLite in `target/`, `@AutoConfigureTestDatabase(replace = NONE)` |

- Business rules (PR-2 to PR-9) are tested at service level. Validation (PR-1),
  status codes and the `errorCode` field are tested at controller level.
- Coverage gate: JaCoCo, 80% line and branch, on `mvn verify`.
