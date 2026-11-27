import { useState } from "react";
import { api, Summary } from "../api";

export default function Reports() {
  const [from, setFrom] = useState("");
  const [to, setTo] = useState("");
  const [data, setData] = useState<Summary | null>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setError("");
    setData(null);
    try {
      setData(await api.summary(from, to));
    } catch (e) {
      setError((e as Error).message);
    }
  };

  return (
    <div>
      <h2>Reports</h2>
      <div className="card">
        <input data-testid="report-from" type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
        <input data-testid="report-to" type="date" value={to} onChange={(e) => setTo(e.target.value)} />
        <button data-testid="report-run-btn" onClick={run}>Generate</button>
        {error && <div className="error" data-testid="report-error">{error}</div>}
      </div>
      {data && (
        <div className="card" data-testid="report-result">
          <p>Income: <span data-testid="report-income">{data.totalIncome.toFixed(2)}</span></p>
          <p>Expense: <span data-testid="report-expense">{data.totalExpense.toFixed(2)}</span></p>
          <p>Balance: <span data-testid="report-balance">{data.balance.toFixed(2)}</span></p>
        </div>
      )}
    </div>
  );
}
