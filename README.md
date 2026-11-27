# FinanceFlow - Financial Tracker + Test Automation

A small personal finance tracker (income, expenses, budgets, reports) built as the **application under test**,
together with the QA work around it: manual test cases, Selenium/TestNG UI automation, Playwright (TypeScript)
UI + API automation, a Postman collection and SQL checks.

```
financeflow/
├── backend/             Spring Boot 3 REST API (Java 17)
├── frontend/            React + TypeScript (Vite)
├── db/                  schema, test data, SQL verification queries, docker-compose for MySQL
├── selenium-tests/      Selenium WebDriver + TestNG (Page Object Model, Maven)
├── playwright-tests/    Playwright + TypeScript (UI + API)
├── postman/             Collection + environment
├── docs/                test plan, 121 test cases (csv), bug report template
└── .github/workflows/   CI that runs the Playwright suite
```

## Tech stack
Java, Spring Boot, React, TypeScript, MySQL, Selenium WebDriver, TestNG, Playwright, Postman, SQL, Jira

## Run the application

**1. Database** (or skip and use the H2 `dev` profile)
```bash
cd db && docker compose up -d
```

**2. Backend** - http://localhost:8080
```bash
cd backend
mvn spring-boot:run                                   # MySQL
# mvn spring-boot:run -Dspring-boot.run.profiles=dev  # in-memory H2, no MySQL needed
```
Seed users: `test@financeflow.com / Test@1234` and `other@financeflow.com / Other@1234`

**3. Frontend** - http://localhost:5173
```bash
cd frontend && npm install && npm run dev
```

## Run the tests

**Selenium + TestNG**
```bash
cd selenium-tests
mvn test                                  # regression suite (testng.xml)
mvn test -DsuiteXmlFile=smoke.xml         # smoke only
mvn test -Dheadless=false -Dbrowser=firefox
```
DB-parity checks read MySQL directly; change `db.*` in `src/test/resources/config.properties` if needed.
(When running against the H2 profile, skip tests that use `DbUtil`.)

**Playwright (TypeScript)**
```bash
cd playwright-tests
npm install && npx playwright install
npm test                 # everything
npm run test:smoke       # @smoke only
npm run test:api         # API tests only
npm run report           # open HTML report
```

**Postman**
Import `postman/FinanceFlow.postman_collection.json` and `postman/local.postman_environment.json`, run the
collection (Auth folder first, it saves the token). Or: `newman run postman/FinanceFlow.postman_collection.json -e postman/local.postman_environment.json`

**SQL checks** - `db/verification-queries.sql` (totals, boundary dates, rounding, permissions, orphan rows).

## Test coverage
`docs/test-cases.csv` has 121 cases across Login, Dashboard, Expense Tracking, Budgets, Transactions and Reports
(Functional, Regression, Smoke, UI) with priority and where each one is automated.
Edge cases covered: boundary dates, rounding / 2-decimal precision, amount limits, permissions (user A vs user B), duplicates.

## Notes
- Auth is a simple in-memory bearer token store (tokens reset on backend restart) - fine for a test target.
- Test data created by automation uses `AUTO_` / `pw_` description prefixes and is cleaned up afterwards.
