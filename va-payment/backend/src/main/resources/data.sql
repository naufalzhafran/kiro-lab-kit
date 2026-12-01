-- All data is dummy. Passwords: andi / andi123, budi / budi123, admin / admin123
INSERT OR IGNORE INTO customers VALUES
  (1, 'andi',  'b70c3af3c8eca0bb7cc21a6167c20e38f4f4e1b6', 'Andi Pratama',  '081200000001', '3171000000000001', '1000000001', 'CUSTOMER'),
  (2, 'budi',  '30a96cdbc1205b1ed4ae399350fe8f6d839f32cc', 'Budi Santoso',  '081200000002', '3171000000000002', '1000000002', 'CUSTOMER'),
  (3, 'admin', 'f865b53623b121fd34ee5426c792e5c33af8c227', 'Ops Admin',     '081200000003', '3171000000000003', '1000000003', 'ADMIN');

INSERT OR IGNORE INTO billers VALUES
  ('LABSHOP', 'Lab Shop',       '88081'),
  ('LABUNIV', 'Lab University', '88082'),
  ('LABINS',  'Lab Insurance',  '88083');

INSERT OR IGNORE INTO virtual_accounts VALUES
  ('8808100001234567', 1, 'LABSHOP', 'Order #A-1001 headphones', '450000.00',  'PENDING', '2026-11-27T01:00:00Z', '2099-01-01T00:00:00Z', NULL, NULL),
  ('8808200007654321', 1, 'LABUNIV', 'Semester fee 2026/2',      '7500000.00', 'PENDING', '2026-11-27T01:05:00Z', '2099-01-01T00:00:00Z', NULL, NULL),
  ('8808300001111222', 2, 'LABINS',  'Car insurance Dec 2026',   '325000.00',  'PAID',    '2026-11-26T02:00:00Z', '2026-11-27T02:00:00Z', '2026-11-26T03:10:00Z', 'BRF-0001');
