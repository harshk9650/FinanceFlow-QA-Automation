import { Navigate, NavLink, Route, Routes, useNavigate } from "react-router-dom";
import { getToken } from "./api";
import Login from "./pages/Login";
import Dashboard from "./pages/Dashboard";
import Transactions from "./pages/Transactions";
import Budgets from "./pages/Budgets";
import Reports from "./pages/Reports";

function Protected({ children }: { children: JSX.Element }) {
  return getToken() ? children : <Navigate to="/login" replace />;
}

function Layout({ children }: { children: JSX.Element }) {
  const nav = useNavigate();
  const logout = () => {
    localStorage.removeItem("ff_token");
    localStorage.removeItem("ff_name");
    nav("/login");
  };
  return (
    <div>
      <header className="topbar">
        <strong>FinanceFlow</strong>
        <nav>
          <NavLink to="/dashboard">Dashboard</NavLink>
          <NavLink to="/transactions">Transactions</NavLink>
          <NavLink to="/budgets">Budgets</NavLink>
          <NavLink to="/reports">Reports</NavLink>
        </nav>
        <span data-testid="welcome">Hi, {localStorage.getItem("ff_name")}</span>
        <button data-testid="logout-btn" onClick={logout}>Logout</button>
      </header>
      <main>{children}</main>
    </div>
  );
}

export default function App() {
  const wrap = (el: JSX.Element) => (
    <Protected>
      <Layout>{el}</Layout>
    </Protected>
  );
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/dashboard" element={wrap(<Dashboard />)} />
      <Route path="/transactions" element={wrap(<Transactions />)} />
      <Route path="/budgets" element={wrap(<Budgets />)} />
      <Route path="/reports" element={wrap(<Reports />)} />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
