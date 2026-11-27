import { useEffect, useState } from "react";
import { api, Summary, Txn } from "../api";

const fmt = (n: number) => n.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

export default function Dashboard() {
  const [summary, setSummary] = useState<Summary | null>(null);
  const [recent, setRecent] = useState<Txn[]>([]);

  useEffect(() => {
    const now = new Date();
    const from = new Date(now.getFullYear(), now.getMonth(), 1).toLocaleDateString("en-CA");
    const to = new Date(now.getFullYear(), now.getMonth() + 1, 0).toLocaleDateString("en-CA");
    api.summary(from, to).then(setSummary);
    api.transactions().then((t) => setRecent(t.slice(0, 5)));
  }, []);

  return (
    <div>
      <h2>Dashboard (this month)</h2>
      <div className="cards">
        <div className="card">Income<h3 data-testid="total-income">{summary ? fmt(summary.totalIncome) : "-"}</h3></div>
        <div className="card">Expenses<h3 data-testid="total-expense">{summary ? fmt(summary.totalExpense) : "-"}</h3></div>
        <div className="card">Balance<h3 data-testid="balance">{summary ? fmt(summary.balance) : "-"}</h3></div>
      </div>
      <div className="card">
        <h3>Recent transactions</h3>
        <table data-testid="recent-table">
          <tbody>
            {recent.map((t) => (
              <tr key={t.id}><td>{t.txnDate}</td><td>{t.category}</td><td>{t.type}</td><td>{fmt(t.amount)}</td></tr>
            ))}
          </tbody>
        </table>
        {recent.length === 0 && <p data-testid="no-data">No transactions yet</p>}
      </div>
    </div>
  );
}
