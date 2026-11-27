import { FormEvent, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api";

export default function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const nav = useNavigate();

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError("");
    if (!email || !password) {
      setError("Email and password are required");
      return;
    }
    try {
      const res = await api.login(email, password);
      localStorage.setItem("ff_token", res.token);
      localStorage.setItem("ff_name", res.name);
      nav("/dashboard");
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <form className="card login-box" onSubmit={submit}>
      <h2>Sign in</h2>
      <input data-testid="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
      <input data-testid="password" type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} />
      {error && <div className="error" data-testid="login-error">{error}</div>}
      <button data-testid="login-btn" type="submit">Login</button>
    </form>
  );
}
