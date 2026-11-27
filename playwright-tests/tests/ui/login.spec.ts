import { test, expect } from "@playwright/test";
import { loginViaUi } from "../../helpers/ui";

test.describe("Login", () => {
  test("valid user lands on dashboard @smoke", async ({ page }) => {
    await loginViaUi(page);
    await expect(page).toHaveURL(/dashboard/);
    await expect(page.getByTestId("welcome")).toContainText("Test User");
  });

  test("wrong password shows error", async ({ page }) => {
    await loginViaUi(page, "test@financeflow.com", "WrongPass1");
    await expect(page.getByTestId("login-error")).toHaveText("Invalid email or password");
    await expect(page).toHaveURL(/login/);
  });

  test("empty form shows validation message", async ({ page }) => {
    await page.goto("/login");
    await page.getByTestId("login-btn").click();
    await expect(page.getByTestId("login-error")).toHaveText("Email and password are required");
  });

  test("unauthenticated user is redirected from protected page", async ({ page }) => {
    await page.goto("/budgets");
    await expect(page).toHaveURL(/login/);
  });

  test("logout clears session @smoke", async ({ page }) => {
    await loginViaUi(page);
    await page.getByTestId("logout-btn").click();
    await expect(page).toHaveURL(/login/);
    await page.goto("/dashboard");
    await expect(page).toHaveURL(/login/);
  });
});
