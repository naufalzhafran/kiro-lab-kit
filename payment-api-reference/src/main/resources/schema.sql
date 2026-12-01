-- Money is stored as TEXT (BigDecimal.toPlainString()), times as ISO-8601 UTC TEXT.
CREATE TABLE IF NOT EXISTS accounts (
  account_number TEXT PRIMARY KEY,
  owner_name     TEXT NOT NULL,
  balance        TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS bills (
  bill_number   TEXT PRIMARY KEY,
  biller        TEXT NOT NULL,
  customer_name TEXT NOT NULL,
  amount        TEXT NOT NULL,
  status        TEXT NOT NULL   -- UNPAID | PAID
);

CREATE TABLE IF NOT EXISTS inquiries (
  inquiry_id    TEXT PRIMARY KEY,
  bill_number   TEXT NOT NULL REFERENCES bills (bill_number),
  biller        TEXT NOT NULL,
  customer_name TEXT NOT NULL,
  amount        TEXT NOT NULL,
  admin_fee     TEXT NOT NULL,
  total         TEXT NOT NULL,
  created_at    TEXT NOT NULL,
  expires_at    TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS payments (
  id               INTEGER PRIMARY KEY AUTOINCREMENT,
  reference_number TEXT NOT NULL UNIQUE,
  inquiry_id       TEXT NOT NULL UNIQUE REFERENCES inquiries (inquiry_id),
  bill_number      TEXT NOT NULL UNIQUE REFERENCES bills (bill_number),  -- PR-8
  source_account   TEXT NOT NULL REFERENCES accounts (account_number),
  total            TEXT NOT NULL,
  paid_at          TEXT NOT NULL
);
