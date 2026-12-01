# Requirements Document

## Introduction

The Bill Payment API lets a Lab Bank customer pay a PLN, PDAM or Telkom bill from
their account in two steps: an inquiry that shows what they will pay, and a pay
call that settles it. It implements docs/PRD.md (rules PR-1 to PR-9).

## Requirements

### Requirement 1: Bill inquiry

**User Story:** As a customer, I want to enter my bill number and see the biller, my name, the amount, the admin fee and the total, so that I know what I will pay.

#### Acceptance Criteria

1. WHEN a customer sends an inquiry with a 12-digit bill number of an UNPAID bill THE SYSTEM SHALL return an inquiry id, the bill number, biller, customer name, amount, an admin fee of 2500.00, the total and the expiry time. (PR-4)
2. THE SYSTEM SHALL compute the total as the bill amount plus the admin fee, as BigDecimal with scale 2. (PR-4)
3. WHEN an inquiry is created THE SYSTEM SHALL set its expiry time to exactly 15 minutes after the creation time, taken from the injected Clock. (PR-5)
4. IF the bill number is missing or is not exactly 12 digits THEN THE SYSTEM SHALL reject the request with 400 and a field error, without looking up the bill. (PR-1)
5. IF no bill has the given bill number THEN THE SYSTEM SHALL reject the inquiry with 404 and errorCode BILL_NOT_FOUND. (PR-2)
6. IF the bill is already PAID THEN THE SYSTEM SHALL reject the inquiry with 422 and errorCode BILL_ALREADY_PAID. (PR-3)

### Requirement 2: Pay an inquiry

**User Story:** As a customer, I want to confirm an inquiry and pay it from my account, so that my bill is settled.

#### Acceptance Criteria

1. WHEN a customer pays a valid inquiry from an account with enough balance THE SYSTEM SHALL debit the account by the total, mark the bill PAID and store the payment, in one transaction. (PR-9)
2. IF the inquiry id is missing, or the source account is not exactly 10 digits, THEN THE SYSTEM SHALL reject the request with 400 and a field error. (PR-1)
3. IF no inquiry has the given id THEN THE SYSTEM SHALL reject the payment with 404 and errorCode INQUIRY_NOT_FOUND.
4. IF the current time is more than 15 minutes after the inquiry was created THEN THE SYSTEM SHALL reject the payment with 422 and errorCode INQUIRY_EXPIRED, and SHALL NOT debit the account. A payment at exactly 15 minutes is accepted. (PR-5)
5. IF the bill of the inquiry is already PAID THEN THE SYSTEM SHALL reject the payment with 422 and errorCode BILL_ALREADY_PAID, and SHALL NOT debit the account again. (PR-8)
6. IF the total is more than 10000000.00 THEN THE SYSTEM SHALL reject the payment with 422 and errorCode LIMIT_EXCEEDED. A total of exactly 10000000.00 is accepted. (PR-7)
7. IF no account has the given source account number THEN THE SYSTEM SHALL reject the payment with 404 and errorCode ACCOUNT_NOT_FOUND.
8. IF the account balance is less than the total THEN THE SYSTEM SHALL reject the payment with 422 and errorCode INSUFFICIENT_BALANCE, and SHALL NOT debit the account. A balance exactly equal to the total is enough. (PR-6)
9. IF any step of the payment fails after the debit THEN THE SYSTEM SHALL roll back the debit, the bill status and the payment row together. (PR-9)

### Requirement 3: Receipt

**User Story:** As a customer, I want a receipt with a reference number after I pay, so that I can prove the payment.

#### Acceptance Criteria

1. WHEN a payment succeeds THE SYSTEM SHALL return 201 with the reference number, bill number, source account, total, balance after the payment and the payment time. (PR-9)
2. THE SYSTEM SHALL give every payment a unique reference number in the form `PAY` + date in WIB (`yyyyMMdd`) + `-` + 8 characters. (PR-9)

### Requirement 4: Sample data

**User Story:** As a trainer, I want sample accounts and bills loaded on start, so that the API can be tried right away.

#### Acceptance Criteria

1. WHEN the application starts THE SYSTEM SHALL create the tables if they don't exist and load the accounts and bills from docs/PRD.md section 6, without overwriting rows that already exist.
