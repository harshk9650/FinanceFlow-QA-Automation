import { test, expect } from "@playwright/test";
import { loginViaUi } from "../../helpers/ui";
import { login, createTxn, deleteTxn } from "../../helpers/api";

test.describe("Reports", () => {
  test("report totals match what was created via API", async ({ page, request }) => {
    const token = await login(request);
    // far-away dates so existing data cannot interfere
    const ids: number[] = [];
    for (const t of [
      { amount: 1000.1, type: "INCOME" as const, category: "Salary", txnDate: "2031-03-01" },
      { amount: 200.2, type: "EXPENSE" as const, category: "Food", txnDate: "2031-03-31" },
      { amount: 0.3, type: "EXPENSE" as const, category: "Misc", txnDate: "2031-03-15" },
    ]) {
      const res = await createTxn(request, token, { ...t, description: "pw_report" });
      ids.push((await res.json()).id);
    }

    await loginViaUi(page);
    await page.goto("/reports");
    await page.getByTestId("report-from").fill("2031-03-01");
    await page.getByTestId("report-to").fill("2031-03-31");
    await page.getByTestId("report-run-btn").click();

    await expect(page.getByTestId("report-income")).toHaveText("1000.10");
    await expect(page.getByTestId("report-expense")).toHaveText("200.50");
    await expect(page.getByTestId("report-balance")).toHaveText("799.60");

    for (const id of ids) await deleteTxn(request, token, id);
  });

  test("to-date before from-date shows an error", async ({ page }) => {
    await loginViaUi(page);
    await page.goto("/reports");
    await page.getByTestId("report-from").fill("2026-11-30");
    await page.getByTestId("report-to").fill("2026-11-01");
    await page.getByTestId("report-run-btn").click();
    await expect(page.getByTestId("report-error")).toBeVisible();
  });
});
