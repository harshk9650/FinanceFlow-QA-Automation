import { FormEvent, useEffect, useState } from "react";
import { api, Txn } from "../api";

const CATEGORIES = ["Food", "Transport", "Rent", "Salary", "Shopping", "Misc"];

export default function Transactions() {
  const [list, setList] = useState<Txn[]>([]);
  const [amount, setAmount] = useState("");
  const [type, setType] = useState<"INCOME" | "EXPENSE">("EXPENSE");
  const [category, setCategory] = useState("Food");
  const [description, setDescription] = useState("");
  const [date, setDate] = useState(new Date().toLocaleDateString("en-CA"));
  const [error, setError] = useState("");

  const load = () => api.transactions().then(setList);
  useEffect(() => { load(); }, []);

  const add = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    try {
      await api.addTransaction({ amount: Number(amount), type, category, description, txnDate: date });
      setAmount("");
      setDescription("");
      load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const remove = async (id: number) => {
    await api.deleteTransaction(id);
    load();
  };

  return (
    <div>
      <h2>Transactions</h2>
      <form className="card" onSubmit={add}>
        <input data-testid="txn-amount" placeholder="Amount" value={amount} onChange={(e) => setAmount(e.target.value)} />
        <select data-testid="txn-type" value={type} onChange={(e) => setType(e.target.value as "INCOME" | "EXPENSE")}>
          <option value="EXPENSE">Expense</option>
          <option value="INCOME">Income</option>
        </select>
        <select data-testid="txn-category" value={category} onChange={(e) => setCategory(e.target.value)}>
          {CATEGORIES.map((c) => <option key={c}>{c}</option>)}
        </select>
        <input data-testid="txn-description" placeholder="Description" value={description} onChange={(e) => setDescription(e.target.value)} />
        <input data-testid="txn-date" type="date" value={date} onChange={(e) => setDate(e.target.value)} />
        <button data-testid="txn-add-btn" type="submit">Add</button>
        {error && <div className="error" data-testid="txn-error">{error}</div>}
      </form>
      <div className="card">
        <table data-testid="txn-table">
          <thead><tr><th>Date</th><th>Category</th><th>Description</th><th>Type</th><th>Amount</th><th></th></tr></thead>
          <tbody>
            {list.map((t) => (
              <tr key={t.id} data-testid="txn-row">
                <td>{t.txnDate}</td><td>{t.category}</td><td>{t.description}</td><td>{t.type}</td>
                <td data-testid="txn-row-amount">{t.amount.toFixed(2)}</td>
                <td><button data-testid="txn-delete-btn" onClick={() => remove(t.id)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
