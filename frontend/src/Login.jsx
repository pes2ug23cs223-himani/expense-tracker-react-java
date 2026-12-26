import { useState } from 'react';

const MESSAGES = {
  400: 'Enter a username and a password of at least 6 characters.',
  401: 'Wrong username or password.',
  409: 'That username is already taken.',
};

export default function Login({ onLogin }) {
  const [isRegister, setIsRegister] = useState(false);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    try {
      const res = await fetch(`/api/auth/${isRegister ? 'register' : 'login'}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      if (!res.ok) return setError(MESSAGES[res.status] || 'Server error. Is the backend running?');
      onLogin(await res.json());
    } catch {
      setError('Cannot reach the server.');
    }
  }

  return (
    <main>
      <h1>{isRegister ? 'Register' : 'Login'}</h1>
      <form onSubmit={submit}>
        <input placeholder="Username" value={username} onChange={(e) => setUsername(e.target.value)} required />{' '}
        <input placeholder="Password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />{' '}
        <button>{isRegister ? 'Register' : 'Login'}</button>
      </form>
      {error && <p role="alert">{error}</p>}
      <p>
        <button onClick={() => { setIsRegister(!isRegister); setError(''); }}>
          {isRegister ? 'I already have an account' : 'Create an account'}
        </button>
      </p>
    </main>
  );
}
