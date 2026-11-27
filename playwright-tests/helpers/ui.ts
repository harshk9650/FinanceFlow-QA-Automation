import { Page } from "@playwright/test";
import { USER } from "./api";

export async function loginViaUi(page: Page, email = USER.email, password = USER.password) {
  await page.goto("/login");
  await page.getByTestId("email").fill(email);
  await page.getByTestId("password").fill(password);
  await page.getByTestId("login-btn").click();
}
