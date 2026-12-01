-- Sample data from docs/PRD.md section 6. INSERT OR IGNORE keeps changes made while the app runs.
INSERT OR IGNORE INTO accounts (account_number, owner_name, balance) VALUES
  ('1000000001', 'Andi Pratama',  '1500000.00'),
  ('1000000002', 'Budi Santoso',  '52500.00'),
  ('1000000003', 'Citra Lestari', '20000000.00');

INSERT OR IGNORE INTO bills (bill_number, biller, customer_name, amount, status) VALUES
  ('512345678901', 'PLN',    'Andi Pratama',  '350000.00',  'UNPAID'),
  ('512345678902', 'PDAM',   'Budi Santoso',  '50000.00',   'UNPAID'),
  ('512345678903', 'TELKOM', 'Citra Lestari', '275000.00',  'PAID'),
  ('512345678904', 'PLN',    'Citra Lestari', '9997500.00', 'UNPAID'),
  ('512345678905', 'PLN',    'Citra Lestari', '9997500.01', 'UNPAID');
