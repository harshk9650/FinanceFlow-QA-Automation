import { test, expect } from "@playwright/test";
import { API_URL, USER } from "../../helpers/api";

test.describe("Auth API", () => {
  test("login returns token and user info @smoke", async ({ request }) => {
    const res = await request.post(`${API_URL}/auth/login`, { data: USER });
    expect(res.status()).toBe(200);
    const body = await res.json();
    expect(body.token).toMatch(/^[0-9a-f-]{36}$/);
    expect(body.email).toBe(USER.email);
    expect(body).not.toHaveProperty("passwordHash");
  });

  test("wrong password gives 401", async ({ request }) => {
    const res = await request.post(`${API_URL}/auth/login`, {
      data: { email: USER.email, password: "nope" },
    });
    expect(res.status()).toBe(401);
    expect((await res.json()).error).toBe("Invalid email or password");
  });

  test("malformed email gives 400", async ({ request }) => {
    const res = await request.post(`${API_URL}/auth/login`, { data: { email: "abc", password: "x" } });
    expect(res.status()).toBe(400);
  });

  test("protected endpoints reject missing token", async ({ request }) => {
    for (const path of ["/transactions", "/budgets?month=2026-11", "/reports/summary?from=2026-11-01&to=2026-11-30"]) {
      const res = await request.get(`${API_URL}${path}`);
      expect(res.status(), path).toBe(401);
    }
  });

  test("protected endpoints reject a random token", async ({ request }) => {
    const res = await request.get(`${API_URL}/transactions`, { headers: { Authorization: "Bearer fake-token" } });
    expect(res.status()).toBe(401);
  });

  test("duplicate registration gives 409", async ({ request }) => {
    const res = await request.post(`${API_URL}/auth/register`, {
      data: { name: "Dup", email: USER.email, password: "Whatever123" },
    });
    expect(res.status()).toBe(409);
  });
});
