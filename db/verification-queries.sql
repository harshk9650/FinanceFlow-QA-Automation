-- ============================================================
-- FinanceFlow: SQL checks used while testing UI / API / DB parity
-- Replace :uid / dates as needed
-- ============================================================
USE financeflow;
SET @uid = (SELECT id FROM users WHERE email = 'test@financeflow.com');

-- 1. Dashboard totals for a month (compare with UI cards and /api/reports/summary)
SELECT
  COALESCE(SUM(CASE WHEN type='INCOME'  THEN amount END),0) AS total_income,
  COALESCE(SUM(CASE WHEN type='EXPENSE' THEN amount END),0) AS total_expense,
  COALESCE(SUM(CASE WHEN type='INCOME' THEN amount ELSE -amount END),0) AS balance
FROM transactions
WHERE user_id = @uid AND txn_date BETWEEN '2026-10-01' AND '2026-10-31';

-- 2. Boundary dates: first and last day of month must be included
SELECT txn_date, amount FROM transactions
WHERE user_id = @uid AND txn_date IN ('2026-10-01','2026-10-31','2026-11-01');

-- 3. Rounding: any amount with more than 2 decimals would indicate a precision bug
SELECT id, amount FROM transactions WHERE amount <> ROUND(amount, 2);

-- 4. Negative / zero amounts should never exist
SELECT id, amount FROM transactions WHERE amount <= 0;

-- 5. Budget vs spend per category
SELECT b.category, b.limit_amount,
       COALESCE(SUM(t.amount),0) AS spent,
       b.limit_amount - COALESCE(SUM(t.amount),0) AS remaining
FROM budgets b
LEFT JOIN transactions t
  ON t.user_id = b.user_id AND t.category = b.category AND t.type = 'EXPENSE'
 AND DATE_FORMAT(t.txn_date, '%Y-%m') = b.month
WHERE b.user_id = @uid AND b.month = '2026-10'
GROUP BY b.id, b.category, b.limit_amount;

-- 4b. Permission check: rows must only belong to their owner
SELECT t.id, t.user_id, u.email FROM transactions t JOIN users u ON u.id = t.user_id
WHERE t.id = :txn_id;

-- 6. Orphan records (transactions without a user)
SELECT t.id FROM transactions t LEFT JOIN users u ON u.id = t.user_id WHERE u.id IS NULL;

-- 7. Duplicate budgets (unique key should prevent this)
SELECT user_id, category, month, COUNT(*) c FROM budgets GROUP BY user_id, category, month HAVING c > 1;
