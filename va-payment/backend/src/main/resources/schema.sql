CREATE TABLE IF NOT EXISTS customers (
    id              INTEGER PRIMARY KEY,
    username        TEXT NOT NULL UNIQUE,
    password_sha1   TEXT NOT NULL,
    full_name       TEXT NOT NULL,
    phone           TEXT NOT NULL,
    nik             TEXT NOT NULL,
    account_number  TEXT NOT NULL,
    role            TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS sessions (
    token        TEXT PRIMARY KEY,
    customer_id  INTEGER NOT NULL,
    created_at   TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS billers (
    code       TEXT PRIMARY KEY,
    name       TEXT NOT NULL,
    va_prefix  TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS virtual_accounts (
    va_number    TEXT PRIMARY KEY,
    customer_id  INTEGER NOT NULL,
    biller_code  TEXT NOT NULL,
    description  TEXT,
    amount       TEXT NOT NULL,
    status       TEXT NOT NULL,
    created_at   TEXT NOT NULL,
    expires_at   TEXT NOT NULL,
    paid_at      TEXT,
    bank_ref     TEXT
);

CREATE TABLE IF NOT EXISTS settlements (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    va_number      TEXT NOT NULL,
    bank_ref       TEXT NOT NULL,
    amount         TEXT NOT NULL,
    payer_account  TEXT NOT NULL,
    settled_at     TEXT NOT NULL
);
