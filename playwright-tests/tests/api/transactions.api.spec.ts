import { test, expect } from "@playwright/test";
import { API_URL, OTHER_USER, authHeader, createTxn, deleteTxn, login } from "../../helpers/api";

test.describe("Transactions API", () => {
  let token: string;
  test.beforeAll(async ({ request }) => {
    token = await login(request);
  });

  test("create returns 201 and echoes the payload @smoke", async ({ request }) => {
    const res = await createTxn(request, token, {
      amount: 123.45, type: "EXPENSE", category: "Food", description: "api_create", txnDate: "2026-11-20",
    });
    expect(res.status()).toBe(201);
    const body = await res.json();
    expect(body.amount).toBe(123.45);
    expect(body.type).toBe("EXPENSE");
    expect(body.txnDate).toBe("2026-11-20");
    expect(body.id).toBeGreaterThan(0);
    await deleteTxn(request, token, body.id);
  });

  const invalid: Array<[string, object]> = [
    ["zero amount", { amount: 0, type: "EXPENSE", category: "Food", txnDate: "2026-11-20" }],
    ["negative amount", { amount: -5, type: "EXPENSE", category: "Food", txnDate: "2026-11-20" }],
    ["3 decimals", { amount: 1.234, type: "EXPENSE", category: "Food", txnDate: "2026-11-20" }],
    ["bad type", { amount: 5, type: "REFUND", category: "Food", txnDate: "2026-11-20" }],
    ["missing category", { amount: 5, type: "EXPENSE", txnDate: "2026-11-20" }],
    ["missing date", { amount: 5, type: "EXPENSE", category: "Food" }],
    ["invalid date", { amount: 5, type: "EXPENSE", category: "Food", txnDate: "2026-02-30" }],
  ];
  for (const [name, data] of invalid) {
    test(`rejects ${name}`, async ({ request }) => {
      const res = await request.post(`${API_URL}/transactions`, { data, headers: authHeader(token) });
      expect(res.status()).toBe(400);
    });
  }

  test("minimum amount 0.01 is accepted", async ({ request }) => {
    const res = await createTxn(request, token, {
      amount: 0.01, type: "EXPENSE", category: "Misc", txnDate: "2026-11-20",
    });
    expect(res.status()).toBe(201);
    await deleteTxn(request, token, (await res.json()).id);
  });

  test("another user cannot read, edit or delete my transaction", async ({ request }) => {
    const created = await createTxn(request, token, {
      amount: 77.77, type: "EXPENSE", category: "Food", description: "api_perm", txnDate: "2026-11-20",
    });
    const { id } = await created.json();
    const otherToken = await login(request, OTHER_USER);

    const list = await request.get(`${API_URL}/transactions`, { headers: authHeader(otherToken) });
    const rows = await list.json();
    expect(rows.find((r: { id: number }) => r.id === id)).toBeUndefined();

    const put = await request.put(`${API_URL}/transactions/${id}`, {
      headers: authHeader(otherToken),
      data: { amount: 1, type: "EXPENSE", category: "Food", txnDate: "2026-11-20" },
    });
    expect(put.status()).toBe(403);

    const del = await request.delete(`${API_URL}/transactions/${id}`, { headers: authHeader(otherToken) });
    expect(del.status()).toBe(403);

    await deleteTxn(request, token, id);
  });

  test("deleting a non-existent id gives 404", async ({ request }) => {
    const res = await deleteTxn(request, token, 99999999);
    expect(res.status()).toBe(404);
  });
});
