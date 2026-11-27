# Bug report template (as used in Jira)

**Summary:** <module> - <what is wrong> (short)

**Environment:** Chrome 12x / Windows 11, frontend `localhost:5173`, backend build `<commit>`, MySQL 8.0

**Severity / Priority:** High / P1

**Preconditions:** Logged in as `test@financeflow.com`; budget Food 2026-10 = 5000.00 exists

**Steps to reproduce**
1. Go to Transactions
2. Add expense: amount `<value>`, category `<cat>`, date `<date>`
3. Open Reports and run `<from>` to `<to>`

**Expected result:** Expense total equals sum of rows (verified with SQL below)

**Actual result:** `<what happened>`

**DB / API evidence**
```sql
SELECT SUM(amount) FROM transactions WHERE user_id = ? AND type='EXPENSE' AND txn_date BETWEEN ? AND ?;
```
`GET /api/reports/summary?from=...&to=...` -> response body attached

**Attachments:** screenshot, HAR / Postman response, console log

**Regression test added:** Playwright `tests/ui/reports.spec.ts` / Selenium `DashboardTest`
