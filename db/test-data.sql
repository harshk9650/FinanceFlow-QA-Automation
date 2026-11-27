-- Sample data used for manual DB verification. Run after the app has created the seed users.
USE financeflow;
SET @uid = (SELECT id FROM users WHERE email = 'test@financeflow.com');

INSERT INTO transactions (user_id, amount, type, category, description, txn_date) VALUES
(@uid, 50000.00, 'INCOME',  'Salary',    'Monthly salary',      '2026-10-01'),
(@uid,  1200.50, 'EXPENSE', 'Food',      'Groceries',           '2026-10-03'),
(@uid,   799.99, 'EXPENSE', 'Transport', 'Fuel',                '2026-10-31'),
(@uid,  2500.00, 'EXPENSE', 'Rent',      'Boundary date test',  '2026-11-01'),
(@uid,     0.01, 'EXPENSE', 'Misc',      'Minimum amount test', '2026-11-15');

INSERT INTO budgets (user_id, category, month, limit_amount) VALUES
(@uid, 'Food', '2026-10', 5000.00),
(@uid, 'Transport', '2026-10', 700.00);
