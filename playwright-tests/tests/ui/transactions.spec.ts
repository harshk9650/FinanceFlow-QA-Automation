import { test, expect } from "@playwright/test";
import { loginViaUi } from "../../helpers/ui";
import { login, createTxn, deleteTxn } from "../../helpers/api";

test.describe("Transactions", () => {
  test.beforeEach(async ({ page }) => {
    await loginViaUi(page);
    await page.goto("/transactions");
  });

  test("add an expense and see it in the table @smoke", async ({ page }) => {
    const desc = `pw_expense_${Date.now()}`;
    await page.getByTestId("txn-amount").fill("450.50");
    await page.getByTestId("txn-category").selectOption("Transport");
    await page.getByTestId("txn-description").fill(desc);
    await page.getByTestId("txn-add-btn").click();

    const row = page.getByTestId("txn-row").filter({ hasText: desc });
    await expect(row).toBeVisible();
    await expect(row.getByTestId("txn-row-amount")).toHaveText("450.50");
  });

  for (const bad of ["0", "-10", "10.555"]) {
    test(`rejects invalid amount "${bad}"`, async ({ page }) => {
      await page.getByTestId("txn-amount").fill(bad);
      await page.getByTestId("txn-description").fill("pw_invalid");
      await page.getByTestId("txn-add-btn").click();
      await expect(page.getByTestId("txn-error")).toContainText("amount");
    });
  }

  test("delete removes the row", async ({ page, request }) => {
    const token = await login(request);
    const desc = `pw_delete_${Date.now()}`;
    const res = await createTxn(request, token, {
      amount: 15.25, type: "EXPENSE", category: "Misc", description: desc, txnDate: "2026-11-10",
    });
    expect(res.status()).toBe(201);

    await page.reload();
    const row = page.getByTestId("txn-row").filter({ hasText: desc });
    await expect(row).toBeVisible();
    await row.getByTestId("txn-delete-btn").click();
    await expect(row).toHaveCount(0);
  });

  test("API-created txn shows on UI with same amount", async ({ page, request }) => {
    const token = await login(request);
    const desc = `pw_sync_${Date.now()}`;
    const res = await createTxn(request, token, {
      amount: 1999.99, type: "INCOME", category: "Salary", description: desc, txnDate: "2026-11-02",
    });
    const { id } = await res.json();

    await page.reload();
    const row = page.getByTestId("txn-row").filter({ hasText: desc });
    await expect(row.getByTestId("txn-row-amount")).toHaveText("1999.99");

    await deleteTxn(request, token, id);
  });
});
