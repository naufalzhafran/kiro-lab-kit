# PRD: Bill Payment

Lab Bank · Payment API · v1.0

## 1. Background

Lab Bank customers want to pay their electricity (PLN), water (PDAM) and phone
(Telkom) bills from their savings account. A payment always has two steps: the
customer first checks the bill (inquiry), sees the amount and the fee, and then
confirms it (pay). This service gives the mobile app and the branch tool one API
for both steps.

## 2. Users

| User | Needs |
|---|---|
| Customer | See what they will pay before they pay, and get a receipt |
| Operations | Trust that no bill is paid twice and no account goes below zero |
| Auditor | One reference number per payment that matches the debit |

## 3. User stories

- **US-1** As a customer, I enter my bill number and see the biller, my name, the amount, the admin fee and the total, so I know what I will pay.
- **US-2** As a customer, I confirm the inquiry and pay it from my account, so the bill is settled.
- **US-3** As a customer, I get a receipt with a reference number after I pay.

## 4. Business rules

| ID | Rule |
|---|---|
| PR-1 | A bill number is exactly 12 digits. An account number is exactly 10 digits. |
| PR-2 | An inquiry for a bill number that doesn't exist is refused: the bill is not found. |
| PR-3 | An inquiry for a bill that is already PAID is refused. |
| PR-4 | Every payment has an admin fee of **Rp2.500,00**. The total is the bill amount plus the fee. |
| PR-5 | An inquiry is valid for **15 minutes**. A payment made exactly 15 minutes after the inquiry is still accepted; after that it is refused as expired, and the customer must inquire again. |
| PR-6 | The source account needs a balance of **at least** the total. A balance exactly equal to the total is enough. |
| PR-7 | The total of one payment is at most **Rp10.000.000,00**. |
| PR-8 | A bill can be paid only once. A second payment for the same bill is refused, and the account is not debited again. |
| PR-9 | Paying debits the account by the total, marks the bill PAID and stores the payment, all together or not at all. Each payment gets a unique reference number. |

All amounts are in rupiah with 2 decimal places.

## 5. Acceptance criteria

- **AC-1** (US-1, PR-4) An inquiry for bill `512345678901` (Rp350.000,00) shows a fee of Rp2.500,00 and a total of Rp352.500,00.
- **AC-2** (US-1, PR-1) An inquiry with bill number `12345` is refused before any lookup.
- **AC-3** (US-1, PR-3) An inquiry for bill `512345678903`, which is already paid, is refused.
- **AC-4** (US-2, PR-6) Budi (balance Rp52.500,00) can pay bill `512345678902` (total Rp52.500,00). His balance is then Rp0,00.
- **AC-5** (US-2, PR-5) A payment 15 minutes and 1 second after the inquiry is refused, and nothing is debited.
- **AC-6** (US-2, PR-7) A payment with a total of Rp10.000.000,00 succeeds. A total of Rp10.000.000,01 is refused.
- **AC-7** (US-2, PR-8) Paying the same inquiry twice debits the account once. The second call is refused.
- **AC-8** (US-3, PR-9) A successful payment returns a reference number, the total and the balance after the payment.

## 6. Sample data

Load this on start so the API can be tried right away.

Accounts:

| Account number | Owner | Balance |
|---|---|---|
| 1000000001 | Andi Pratama | 1.500.000,00 |
| 1000000002 | Budi Santoso | 52.500,00 |
| 1000000003 | Citra Lestari | 20.000.000,00 |

Bills:

| Bill number | Biller | Customer | Amount | Status |
|---|---|---|---|---|
| 512345678901 | PLN | Andi Pratama | 350.000,00 | UNPAID |
| 512345678902 | PDAM | Budi Santoso | 50.000,00 | UNPAID |
| 512345678903 | TELKOM | Citra Lestari | 275.000,00 | PAID |
| 512345678904 | PLN | Citra Lestari | 9.997.500,00 | UNPAID |
| 512345678905 | PLN | Citra Lestari | 9.997.500,01 | UNPAID |

## 7. Out of scope

Login and authentication, partial payments, refunds, paying with a card,
calling real billers (the bills table stands in for them), notifications.
