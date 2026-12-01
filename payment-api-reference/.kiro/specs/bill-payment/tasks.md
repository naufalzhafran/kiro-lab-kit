# Implementation Plan

- [x] 1. Create the schema and sample data
  - `schema.sql` with accounts, bills, inquiries, payments (`CREATE TABLE IF NOT EXISTS`)
  - `data.sql` with the PRD section 6 rows (`INSERT OR IGNORE`)
  - Domain records `Account`, `Bill`, `BillStatus`, `Inquiry`, `Payment`
  - Test: `PaymentApplicationTest.contextLoads`
  - _Requirements: 4.1_

- [x] 2. Add the repositories
  - `BillRepository`, `AccountRepository`, `InquiryRepository`, `PaymentRepository` with `JdbcTemplate`
  - `BillRepository.markPaid` only changes UNPAID to PAID and returns whether it did
  - Test: `BillRepositoryTest.findByNumber_returnsSampleBill`
  - _Requirements: 2.1, 2.5_

- [x] 3. Implement the inquiry in PaymentService
  - `ClockConfig`, `NotFoundException`, `BusinessRuleException`
  - `inquire(billNumber)`: bill not found, already paid, fee, total, 15-minute expiry
  - Test: `PaymentServiceTest.inquire_returnsTotalWithAdminFee`
  - _Requirements: 1.1, 1.2, 1.3, 1.5, 1.6_

- [x] 4. Implement pay in PaymentService
  - `@Transactional pay(inquiryId, sourceAccount)` with the order of checks in design.md
  - Debit, `markPaid`, insert payment, reference number
  - Test: `PaymentServiceTest.pay_debitsAccountAndMarksBillPaid`
  - _Requirements: 2.1, 2.3 – 2.9, 3.2_

- [x] 5. Add the controller and the error handler
  - `PaymentController`, request and response records with Bean Validation
  - `ApiExceptionHandler` with the error table from design.md
  - Test: `PaymentControllerTest.inquiry_returns200WithTotal`
  - _Requirements: 1.4, 2.2, 3.1_

- [ ]* 6. Full unit test suite for PaymentService and PaymentController (optional, done in Session 2)
  - _Requirements: all_
