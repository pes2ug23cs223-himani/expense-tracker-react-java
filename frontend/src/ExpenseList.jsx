import { useEffect, useState } from 'react';
import PieChart from './PieChart.jsx';

const API = '/api/expenses'; // handled by ExpenseController.java

export default function ExpenseList({ user, onUserChange, onLogout }) {
  const categories = user.admin ? ['Platform Fee'] : ['Food', 'Travel', 'Other'];
  const [expenses, setExpenses] = useState([]);
  const [category, setCategory] = useState(categories[0]);
  const [title, setTitle] = useState('');
  const [amount, setAmount] = useState('');
  const [budget, setBudget] = useState(user.budget || '');
  const [newPassword, setNewPassword] = useState('');
  const [target, setTarget] = useState('');
  const [showChart, setShowChart] = useState(false);
  const [message, setMessage] = useState('');

  const now = new Date();
  const month = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  const monthly = expenses.filter((e) => e.createdAt.startsWith(month));
  const total = monthly.reduce((sum, e) => sum + e.amount, 0);
  const over = !user.admin && user.budget > 0 && total > user.budget;

  // Runs a request and shows a message if it fails
  async function call(url, method = 'GET', body) {
    const res = await fetch(url, {
      method,
      headers: body && { 'Content-Type': 'application/json' },
      body: body && JSON.stringify(body),
    });
    if (!res.ok) throw new Error('Request failed. Please check what you entered.');
    const text = await res.text();
    return text ? JSON.parse(text) : null;
  }

  async function run(action, success = '') {
    try {
      await action();
      setExpenses(await call(API));
      setMessage(success);
    } catch (e) {
      setMessage(e.message);
    }
  }

  useEffect(() => { run(async () => {}); }, []);

  function submit(event, action, success) {
    event.preventDefault();
    run(action, success);
  }

  return (
    <main>
      <h1>Expense Tracker</h1>
      <p>Logged in as <b>{user.username}</b>{user.admin && ' (Admin)'} <button onClick={onLogout}>Logout</button></p>

      <form onSubmit={(ev) => submit(ev, async () => {
        await call(API, 'POST', { category, title, amount: Number(amount) });
        setTitle('');
        setAmount('');
      })}>
        <select value={category} onChange={(e) => setCategory(e.target.value)}>
          {categories.map((c) => <option key={c}>{c}</option>)}
        </select>{' '}
        <input placeholder="Title" value={title} onChange={(e) => setTitle(e.target.value)} required />{' '}
        <input placeholder="Amount" type="number" min="0.01" step="0.01" value={amount} onChange={(e) => setAmount(e.target.value)} required />{' '}
        <button>Add</button>
      </form>

      {!user.admin && (
        <form onSubmit={(ev) => submit(ev, async () => {
          onUserChange(await call('/api/auth/budget', 'PUT', { amount: Number(budget) }));
        }, 'Budget saved.')}>
          <p>
            <input placeholder="Monthly budget" type="number" min="0" step="0.01" value={budget} onChange={(e) => setBudget(e.target.value)} required />{' '}
            <button>Set budget</button>
          </p>
        </form>
      )}

      <p><strong>This month: ₹{total.toFixed(2)}</strong></p>
      {over && <p role="alert" style={{ color: 'red' }}>Budget exceeded by ₹{(total - user.budget).toFixed(2)}!</p>}
      {message && <p role="status">{message}</p>}

      <ul>
        {expenses.map((e) => (
          <li key={e.id}>
            {e.createdAt.slice(0, 10)} · {e.category} · {e.title}: ₹{e.amount.toFixed(2)}{' '}
            {(user.admin || e.category !== 'Platform Fee') && (
              <button onClick={() => run(() => call(`${API}/${e.id}`, 'DELETE'))}>Delete</button>
            )}
          </li>
        ))}
      </ul>

      <p>
        <a href="/api/reports/csv">Download CSV</a> | <a href="/api/reports/txt">Download TXT</a> |{' '}
        <button onClick={() => setShowChart(!showChart)}>{showChart ? 'Hide chart' : 'Show chart'}</button>
      </p>
      {showChart && <PieChart expenses={monthly} />}

      <form onSubmit={(ev) => submit(ev, async () => {
        await call('/api/auth/password', 'PUT', { newPassword });
        setNewPassword('');
      }, 'Password changed.')}>
        <p>
          <input placeholder="New password" type="password" minLength="6" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required />{' '}
          <button>Change password</button>
        </p>
      </form>

      {user.admin && (
        <form onSubmit={(ev) => {
          ev.preventDefault();
          if (!window.confirm(`Delete user "${target}" and their expenses?`)) return;
          run(async () => {
            await call(`/api/auth/users/${encodeURIComponent(target)}`, 'DELETE');
            setTarget('');
          }, 'User deleted.');
        }}>
          <input placeholder="Username to delete" value={target} onChange={(e) => setTarget(e.target.value)} required />{' '}
          <button>Delete user</button>
        </form>
      )}
    </main>
  );
}
