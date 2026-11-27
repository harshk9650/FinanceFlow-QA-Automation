import { APIRequestContext, expect } from "@playwright/test";

export const API_URL = process.env.API_URL ?? "http://localhost:8080/api";

export const USER = { email: "test@financeflow.com", password: "Test@1234" };
export const OTHER_USER = { email: "other@financeflow.com", password: "Other@1234" };

export async function login(request: APIRequestContext, creds = USER): Promise<string> {
  const res = await request.post(`${API_URL}/auth/login`, { data: creds });
  expect(res.status(), "login should succeed").toBe(200);
  const body = await res.json();
  return body.token as string;
}

export function authHeader(token: string) {
  return { Authorization: `Bearer ${token}` };
}

export interface TxnPayload {
  amount: number;
  type: "INCOME" | "EXPENSE";
  category: string;
  description?: string;
  txnDate: string;
}

export async function createTxn(request: APIRequestContext, token: string, data: TxnPayload) {
  return request.post(`${API_URL}/transactions`, { data, headers: authHeader(token) });
}

export async function deleteTxn(request: APIRequestContext, token: string, id: number) {
  return request.delete(`${API_URL}/transactions/${id}`, { headers: authHeader(token) });
}
