import { test, expect } from "@playwright/test";
import { API_URL, authHeader, createTxn, deleteTxn, login } from "../../helpers/api";

test.describe("Reports API", () => {
  test("summary is correct and boundary dates are inclusive @smoke", async ({ request }) => {
    const token = await login(request);
    const created: number[] = [];
    const rows = [
      { amount: 500.55, type: "INCOME" as const, category: "Salary", txnDate: "2032-01-01" },  // first day
      { amount: 100.1, type: "EXPENSE" as const, category: "Food", txnDate: "2032-01-31" },    // last day
      { amount: 50, type: "EXPENSE" as const, category: "Food", txnDate: "2031-12-31" },       // outside
      { amount: 70, type: "EXPENSE" as const, category: "Food", txnDate: "2032-02-01" },       // outside
    ];
    for (const r of rows) created.push((await (await createTxn(request, token, r)).json()).id);

    const res = await request.get(`${API_URL}/reports/summary?from=2032-01-01&to=2032-01-31`, {
      headers: authHeader(token),
    });
    expect(res.status()).toBe(200);
    const body = await res.json();
    expect(body.totalIncome).toBeCloseTo(500.55, 2);
    expect(body.totalExpense).toBeCloseTo(100.1, 2);
    expect(body.balance).toBeCloseTo(400.45, 2);

    for (const id of created) await deleteTxn(request, token, id);
  });

  test("floating point sums do not drift (0.1 + 0.2)", async ({ request }) => {
    const token = await login(request);
    const ids: number[] = [];
    for (const amount of [0.1, 0.2]) {
      const r = await createTxn(request, token, { amount, type: "EXPENSE", category: "Misc", txnDate: "2033-05-05" });
      ids.push((await r.json()).id);
    }
    const res = await request.get(`${API_URL}/reports/summary?from=2033-05-05&to=2033-05-05`, { headers: authHeader(token) });
    expect((await res.json()).totalExpense).toBe(0.3);
    for (const id of ids) await deleteTxn(request, token, id);
  });

  test("empty range returns zeros", async ({ request }) => {
    const token = await login(request);
    const res = await request.get(`${API_URL}/reports/summary?from=2040-01-01&to=2040-01-31`, { headers: authHeader(token) });
    const body = await res.json();
    expect([body.totalIncome, body.totalExpense, body.balance]).toEqual([0, 0, 0]);
  });

  test("to before from gives 400", async ({ request }) => {
    const token = await login(request);
    const res = await request.get(`${API_URL}/reports/summary?from=2026-11-30&to=2026-11-01`, { headers: authHeader(token) });
    expect(res.status()).toBe(400);
  });
});
