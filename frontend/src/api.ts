const BASE = "http://localhost:8080/api";

export interface Txn {
  id: number;
  amount: number;
  type: "INCOME" | "EXPENSE";
  category: string;
  description?: string;
  txnDate: string;
}

export interface BudgetStatus {
  id: number;
  category: string;
  month: string;
  limitAmount: number;
  spent: number;
  remaining: number;
  exceeded: boolean;
}

export interface Summary {
  totalIncome: number;
  totalExpense: number;
  balance: number;
}

export const getToken = () => localStorage.getItem("ff_token");

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();
  const res = await fetch(BASE + path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
  });
  if (res.status === 204) return undefined as T;
  const body = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(body.error || "Request failed");
  return body as T;
}

export const api = {
  login: (email: string, password: string) =>
    request<{ token: string; name: string }>("/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    }),
  transactions: () => request<Txn[]>("/transactions"),
  addTransaction: (t: Omit<Txn, "id">) =>
    request<Txn>("/transactions", { method: "POST", body: JSON.stringify(t) }),
  deleteTransaction: (id: number) => request<void>(`/transactions/${id}`, { method: "DELETE" }),
  budgets: (month: string) => request<BudgetStatus[]>(`/budgets?month=${month}`),
  addBudget: (b: { category: string; month: string; limitAmount: number }) =>
    request("/budgets", { method: "POST", body: JSON.stringify(b) }),
  summary: (from: string, to: string) =>
    request<Summary>(`/reports/summary?from=${from}&to=${to}`),
};
