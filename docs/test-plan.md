# FinanceFlow - Test Plan

## 1. Scope
Modules under test: **Login, Dashboard, Expense Tracking, Budgets, Transactions, Reports**.
Out of scope: performance/load testing beyond simple response-time checks, third-party integrations.

## 2. Test types
| Type | What we check | How |
|------|---------------|-----|
| Smoke | App is up, login works, a transaction can be added, dashboard loads | `smoke.xml` (Selenium), `@smoke` tag (Playwright) |
| Functional | Each requirement and validation rule | Manual + automated |
| Regression | Critical flows after every change | Selenium + TestNG, Playwright, Postman collection |
| UI | Layout, labels, masking, responsive behaviour | Manual checklist |
| API | Status codes, payloads, auth, permissions | Postman + Playwright `request` |
| Database | UI/API numbers match MySQL | `db/verification-queries.sql`, `DbUtil` in Selenium |

## 3. Tools
Java 17, Selenium WebDriver, TestNG, Maven - TypeScript, Playwright - Postman - MySQL 8 - Jira (defect tracking).

## 4. Environment
- Frontend: React (Vite) on `localhost:5173`
- Backend: Spring Boot on `localhost:8080`
- DB: MySQL 8 (`financeflow`), seed users `test@financeflow.com` / `other@financeflow.com`

## 5. Edge cases we focus on
- **Boundary dates**: first and last day of a month/range must be included, the day before and after must not.
- **Rounding / precision**: amounts limited to 2 decimals, `0.1 + 0.2 = 0.30`, no float drift in totals.
- **Permissions**: user A must never read, edit or delete user B's data (expect 403, never data).
- **Amount limits**: 0, negative, 0.01, max 9,999,999,999.99, more than 2 decimals.
- **Duplicates**: double-click on Add, duplicate budget for same category + month.

## 6. Entry / exit criteria
- Entry: build deployed, seed data loaded, smoke suite green.
- Exit: all High priority cases executed, no open Critical/High defects, regression suite green.

## 7. Defect handling
Defects are logged in Jira using `docs/bug-report-template.md`. Severity: Critical (data/money wrong or security) - High - Medium - Low.

## 8. Deliverables
`docs/test-cases.csv`, automation code in this repo, Postman collection, SQL queries, execution report.
