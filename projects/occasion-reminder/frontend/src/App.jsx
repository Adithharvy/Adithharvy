import { useEffect, useState } from 'react';
import { api, readSession, saveSession } from './api.js';
import { formatDate } from './dates.js';
import { Icon, Notice } from './components.jsx';
import Auth from './Auth.jsx';
import OccasionForm from './OccasionForm.jsx';
import ImportDialog from './ImportDialog.jsx';
import { Calendar, Dashboard, OccasionList, People } from './Views.jsx';

const NAV = [['dashboard', 'Overview', 'grid'], ['occasions', 'All occasions', 'gift'], ['calendar', 'Calendar', 'calendar'], ['people', 'People', 'people']];
export default function App() {
  const [session, setSession] = useState(readSession), [expired, setExpired] = useState(false), [view, setView] = useState('dashboard');
  const [health, setHealth] = useState(null), [healthError, setHealthError] = useState(''), [revision, setRevision] = useState(0);
  const [modal, setModal] = useState(null), [toast, setToast] = useState(''), [actionError, setActionError] = useState('');
  async function loadHealth() { try { setHealth(await api('/health')); setHealthError(''); } catch (e) { setHealthError(e.message); } }
  useEffect(() => { loadHealth(); const id = setInterval(loadHealth, 60000); return () => clearInterval(id); }, []);
  useEffect(() => {
    const expire = () => { setSession(null); setModal(null); setExpired(true); };
    const storage = () => { setSession(readSession()); setModal(null); setRevision(n => n + 1); };
    window.addEventListener('session-expired', expire); window.addEventListener('storage', storage);
    return () => { window.removeEventListener('session-expired', expire); window.removeEventListener('storage', storage); };
  }, []);
  useEffect(() => { if (!toast) return; const id = setTimeout(() => setToast(''), 4500); return () => clearTimeout(id); }, [toast]);
  function saved(message) { setModal(null); setRevision(n => n + 1); setToast(message); setActionError(''); }
  async function remove(item) {
    if (!confirm(`Delete ${item.personName}'s ${item.title}? This cannot be undone.`)) return;
    try { await api(`/occasions/${item.id}`, { method: 'DELETE' }); saved('Occasion deleted.'); } catch (e) { setActionError(e.message); }
  }
  if (!session) return <Auth expired={expired} onLogin={s => { setSession(s); setExpired(false); setView('dashboard'); setRevision(n => n + 1); }}/>;
  const title = { dashboard: 'A thoughtful overview', occasions: 'Every date, remembered', calendar: 'Make a little space', people: 'Good people. Great moments.' }[view];
  const shared = { today: health?.today, revision, onEdit: item => setModal({ type: 'occasion', item }), onDelete: remove };
  return <div className="app-shell"><aside className="sidebar"><a className="brand" href="/">occasio<span>✳</span></a><p className="sidebar-kicker">KEEP YOUR PEOPLE CLOSE.</p><nav aria-label="Main navigation">{NAV.map(([id, label, icon]) => <button key={id} className={view === id ? 'active' : ''} onClick={() => { setView(id); setActionError(''); }}><Icon name={icon}/>{label}{view === id && <span className="nav-dot"/>}</button>)}</nav><div className="sidebar-note"><span>✧</span><p>It's the little things<br/>they remember.</p><small>Be there for the moments<br/>that matter.</small></div><div className="account"><span className="account-avatar">{session.email[0].toUpperCase()}</span><div><strong>Your personal space</strong><small title={session.email}>{session.email}</small></div><button className="icon-button" aria-label="Log out" onClick={() => { saveSession(null); setSession(null); setModal(null); setExpired(false); }}><Icon name="logout" size={18}/></button></div></aside>
    <main className="workspace"><header className="topbar"><div><p className="eyebrow">{NAV.find(n => n[0] === view)[1]}</p><h1>{title}</h1></div><div className="topbar-actions"><button className="secondary" onClick={() => setModal({ type: 'import' })}><Icon name="upload" size={17}/><span>Import CSV</span></button><button className="primary" disabled={!health} onClick={() => setModal({ type: 'occasion' })}><Icon name="plus" size={18}/>Add occasion</button></div></header>
      <div className="content"><div className="day-heading"><span>{health ? formatDate(health.today, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }) : 'Your personal occasion reminder'}</span><small>{health?.timezone}</small></div>
      {healthError && <Notice error>Cannot reach the server. {healthError} <button className="text-button" onClick={loadHealth}>Retry</button></Notice>}{actionError && <Notice error>{actionError}</Notice>}
      {!health && !healthError && <Notice>Getting your calendar ready…</Notice>}
      {health && view === 'dashboard' && <Dashboard {...shared} onAdd={() => setModal({ type: 'occasion' })} onBrowse={() => setView('occasions')}/>}
      {health && view === 'occasions' && <OccasionList {...shared}/>}{health && view === 'calendar' && <Calendar {...shared}/>}{health && view === 'people' && <People revision={revision} onSaved={saved}/>}
      <footer>Made for meaningful moments.<span>Occasio · By Adith Harvy</span></footer></div>
    </main>{toast && <div className="toast" role="status">✓ {toast}</div>}
    {health && modal?.type === 'occasion' && <OccasionForm item={modal.item} today={health.today} onClose={() => setModal(null)} onSaved={saved}/>}{modal?.type === 'import' && <ImportDialog onClose={() => setModal(null)} onSaved={saved}/>}
  </div>;
}
