import { useState } from 'react';
import { api, saveSession } from './api.js';
import { Icon, Notice } from './components.jsx';

export default function Auth({ onLogin, expired }) {
  const [register, setRegister] = useState(false), [error, setError] = useState(''), [busy, setBusy] = useState(false);
  async function submit(event) {
    event.preventDefault(); setError(''); setBusy(true);
    const values = Object.fromEntries(new FormData(event.currentTarget));
    try {
      const session = await api(`/auth/${register ? 'register' : 'login'}`, { method: 'POST', body: values });
      saveSession(session); onLogin(session);
    } catch (e) { setError(e.message); } finally { setBusy(false); }
  }
  return <main className="auth-layout"><section className="auth-story"><a className="brand" href="/">occasio<span>✳</span></a><div><p className="eyebrow">FOR THE PEOPLE WHO MATTER</p><h1>Small reminders.<br/>Meaningful<br/><em>moments.</em></h1><p>Birthdays, anniversaries, and all the little reasons to make someone's day.</p><div className="story-art" aria-hidden="true"><div className="art-card"><span>MAKE A LITTLE TIME</span><Icon name="gift" size={64}/><strong>To celebrate.</strong></div><span className="art-star">✳</span></div></div><p className="auth-credit">Made with care · Adith Harvy</p></section>
    <section className="auth-panel"><div className="auth-form"><p className="eyebrow">YOUR THOUGHTFUL LITTLE ASSISTANT</p><h2>{register ? 'Make room for moments.' : 'Good to see you.'}</h2><p>{register ? 'Start remembering the dates that mean something.' : 'Your people. Their special days. All in one place.'}</p>
      {expired && <Notice>Your session expired. Log in to continue.</Notice>}
      {error && <Notice error>{error}</Notice>}
      <form onSubmit={submit}><label>Email address<input name="email" type="email" autoComplete="email" required maxLength="254" placeholder="you@example.com"/></label><label>Password<input name="password" type="password" minLength="10" maxLength="72" pattern="[ -~]+" title="Use 10–72 printable ASCII characters" autoComplete={register ? 'new-password' : 'current-password'} required placeholder="At least 10 characters"/></label>
      {register && <p className="hint">Use 10–72 printable ASCII characters. Your password is securely hashed.</p>}
      <button className="primary full" disabled={busy}>{busy ? 'Please wait…' : register ? 'Create account' : 'Log in'}<Icon name="arrow" size={17}/></button></form>
      <p className="auth-switch">{register ? 'Already have an account?' : 'New here?'} <button className="text-button" onClick={() => { setRegister(!register); setError(''); }}>{register ? 'Log in' : 'Create an account'}</button></p>
      <p className="hint privacy-note">Your reminders are private to your account.</p></div></section></main>;
}
