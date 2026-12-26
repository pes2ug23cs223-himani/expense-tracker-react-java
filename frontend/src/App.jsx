import { useEffect, useState } from 'react';
import ExpenseList from './ExpenseList.jsx';
import Login from './Login.jsx';

export default function App() {
  const [user, setUser] = useState(null);

  useEffect(() => {
    fetch('/api/auth/me')
      .then((res) => (res.ok ? res.json() : null))
      .then((found) => found && setUser(found))
      .catch(() => {});
  }, []);

  async function logout() {
    await fetch('/api/auth/logout', { method: 'POST' });
    setUser(null);
  }

  return user
    ? <ExpenseList user={user} onUserChange={setUser} onLogout={logout} />
    : <Login onLogin={setUser} />;
}
