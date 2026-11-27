import { test, expect } from "@playwright/test";
import { API_URL, authHeader, createTxn, deleteTxn, login } from "../../helpers/api";

test("budget status reflects spending and flags exceeded @smoke", async ({ request }) => {
  const token = await login(request);
  const month = "2034-07";

  const b = await request.post(`${API_URL}/budgets`, {
    headers: authHeader(token),
    data: { category: "Shopping", month, limitAmount: 1000 },
  });
  // 409 is fine if a previous run left it behind
  expect([201, 409]).toContain(b.status());

  const t = await createTxn(request, token, { amount: 1200.5, type: "EXPENSE", category: "Shopping", txnDate: "2034-07-31" });
  const txnId = (await t.json()).id;

  const res = await request.get(`${API_URL}/budgets?month=${month}`, { headers: authHeader(token) });
  const list = await res.json();
  const row = list.find((x: { category: string }) => x.category === "Shopping");
  expect(row.spent).toBeCloseTo(1200.5, 2);
  expect(row.remaining).toBeCloseTo(-200.5, 2);
  expect(row.exceeded).toBe(true);

  await deleteTxn(request, token, txnId);
  if (row.id) await request.delete(`${API_URL}/budgets/${row.id}`, { headers: authHeader(token) });
});

test("invalid month format gives 400", async ({ request }) => {
  const token = await login(request);
  const res = await request.post(`${API_URL}/budgets`, {
    headers: authHeader(token),
    data: { category: "Food", month: "2026-13", limitAmount: 500 },
  });
  expect(res.status()).toBe(400);
});
