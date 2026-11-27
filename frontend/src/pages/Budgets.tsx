import { FormEvent, useEffect, useState } from "react";
import { api, BudgetStatus } from "../api";

export default function Budgets() {
  const [month, setMonth] = useState(new Date().toLocaleDateString("en-CA").slice(0, 7));
  const [list, setList] = useState<BudgetStatus[]>([]);
  const [category, setCategory] = useState("Food");
  const [limit, setLimit] = useState("");
  const [error, setError] = useState("");

  const load = () => api.budgets(month).then(setList).catch((e) => setError(e.message));
  useEffect(() => { load(); }, [month]);

  const add = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    try {
      await api.addBudget({ category, month, limitAmount: Number(limit) });
      setLimit("");
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div>
      <h2>Budgets</h2>
      <form className="card" onSubmit={add}>
        <input data-testid="budget-month" type="month" value={month} onChange={(e) => setMonth(e.target.value)} />
        <select data-testid="budget-category" value={category} onChange={(e) => setCategory(e.target.value)}>
          {["Food", "Transport", "Rent", "Shopping", "Misc"].map((c) => <option key={c}>{c}</option>)}
        </select>
        <input data-testid="budget-limit" placeholder="Limit" value={limit} onChange={(e) => setLimit(e.target.value)} />
        <button data-testid="budget-add-btn" type="submit">Set budget</button>
        {error && <div className="error" data-testid="budget-error">{error}</div>}
      </form>
      <div className="card">
        <table>
          <thead><tr><th>Category</th><th>Limit</th><th>Spent</th><th>Remaining</th></tr></thead>
          <tbody>
            {list.map((b) => (
              <tr key={b.id} data-testid="budget-row">
                <td>{b.category}</td><td>{b.limitAmount.toFixed(2)}</td><td>{b.spent.toFixed(2)}</td>
                <td className={b.exceeded ? "over" : ""} data-testid="budget-remaining">{b.remaining.toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
