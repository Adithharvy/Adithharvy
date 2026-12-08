import { useEffect, useState } from 'react';
import { allPages, api, query } from './api.js';
import { useResource } from './useResource.js';
import { addDays, calendarCells, formatDate, isoDate, MONTHS, monthRange, parseDate } from './dates.js';
import { Dialog, Empty, Icon, Notice, OccasionRow, Pager } from './components.jsx';

function ResourceList({ resource, onEdit, onDelete, emptyText }) {
  if (resource.loading) return <Notice>Loading your occasions…</Notice>;
  if (resource.error) return <Notice error>{resource.error}</Notice>;
  if (!resource.data?.items.length) return <Empty title={emptyText}/>;
  return <div>{resource.data.items.map(item => <OccasionRow key={item.id} item={item} onEdit={onEdit} onDelete={onDelete}/>)}</div>;
}
export function Dashboard({ today, revision, onEdit, onDelete, onAdd, onBrowse }) {
  const [page, setPage] = useState(0), [todayPage, setTodayPage] = useState(0);
  useEffect(() => { setPage(0); setTodayPage(0); }, [revision, today]);
  const todays = useResource(`/occasions?${query({ from: today, to: today, page: todayPage, size: 5 })}`, revision);
  const upcoming = useResource(`/occasions?${query({ from: addDays(today, 1), to: addDays(today, 30), page, size: 5 })}`, revision);
  const all = useResource('/occasions?size=1', revision);
  return <>
    <section className="welcome-banner"><div><p className="eyebrow">A LITTLE THOUGHT GOES A LONG WAY</p><h2>Good days begin<br/>with <em>remembering.</em></h2><p>Keep the dates. Make the moments count.</p><button className="text-button" onClick={onAdd}>Remember someone new <Icon name="arrow" size={16}/></button></div><div className="banner-art" aria-hidden="true"><div className="banner-gift"><Icon name="gift" size={82}/><span>for someone special</span></div><span className="spark s1">✳</span><span className="spark s2">✧</span><span className="spark s3">✧</span></div></section>
    <section className="stats" aria-label="Occasion totals">{[
      ['Today’s moments', todays.data?.totalElements, 'gift', 'peach', 'A good day to reach out'],
      ['Next 30 days', upcoming.data?.totalElements, 'calendar', 'sage', 'A little time to plan ahead'],
      ['Occasions remembered', all.data?.totalElements, 'heart', 'lavender', 'Every date has a story'],
    ].map(([label, count, icon, color, caption]) => <div className="stat" key={label}><div><span>{label}</span><strong>{count ?? '—'}</strong><p>{caption}</p></div><span className={`stat-icon ${color}`}><Icon name={icon} size={23}/></span></div>)}</section>
    <section className="panel"><div className="section-heading"><div><p className="eyebrow">MAKE THEIR DAY</p><h2>Happening today <span className="small-count">{todays.data?.totalElements ?? '…'}</span></h2></div><span className="date-label">{formatDate(today, { day: 'numeric', month: 'long' })}</span></div><ResourceList resource={todays} onEdit={onEdit} onDelete={onDelete} emptyText="A quiet day on the calendar"/><Pager data={todays.data} onPage={setTodayPage}/></section>
    <section className="panel"><div className="section-heading"><div><p className="eyebrow">SOMETHING TO LOOK FORWARD TO</p><h2>Just around the corner</h2></div><button className="text-button" onClick={onBrowse}>View all <Icon name="arrow" size={16}/></button></div><ResourceList resource={upcoming} onEdit={onEdit} onDelete={onDelete} emptyText="The next 30 days are clear"/><Pager data={upcoming.data} onPage={setPage}/></section>
  </>;
}
export function Filters({ value, onChange }) {
  return <div className="filters"><label className="search-field"><span className="sr-only">Search occasions</span><Icon name="search"/><input placeholder="Search people, occasions or notes…" value={value.search} onChange={e => onChange({ ...value, search: e.target.value })}/></label><label><span className="sr-only">Category filter</span><input list="filter-categories" placeholder="All categories" maxLength="40" value={value.category} onChange={e => onChange({ ...value, category: e.target.value })}/><datalist id="filter-categories"><option>Family</option><option>Friends</option><option>Work</option><option>Other</option></datalist></label><label><span className="sr-only">Month filter</span><select value={value.month} onChange={e => onChange({ ...value, month: e.target.value })}><option value="">All months</option>{MONTHS.map((m, i) => <option key={m} value={i + 1}>{m}</option>)}</select></label><button className="text-button" onClick={() => onChange({ search: '', category: '', month: '' })}>Clear</button></div>;
}
export function OccasionList({ revision, onEdit, onDelete }) {
  const [filters, setFilters] = useState({ search: '', category: '', month: '' }), [debounced, setDebounced] = useState(filters), [page, setPage] = useState(0);
  useEffect(() => { const id = setTimeout(() => { setDebounced(filters); setPage(0); }, 250); return () => clearTimeout(id); }, [filters]);
  useEffect(() => setPage(0), [revision]);
  const resource = useResource(`/occasions?${query({ ...debounced, page, size: 10 })}`, revision);
  return <section className="panel"><div className="section-heading"><div><p className="eyebrow">EVERY SPECIAL DAY</p><h2>Your occasions</h2></div><span className="date-label">Sorted by next occurrence</span></div><Filters value={filters} onChange={setFilters}/><ResourceList resource={resource} onEdit={onEdit} onDelete={onDelete} emptyText="No matching occasions"/><Pager data={resource.data} onPage={setPage}/></section>;
}
export function Calendar({ today, revision, onEdit }) {
  const initial = parseDate(today), [cursor, setCursor] = useState({ year: initial.getFullYear(), month: initial.getMonth() });
  const [filters, setFilters] = useState({ search: '', category: '', month: '' });
  const [events, setEvents] = useState([]), [loading, setLoading] = useState(true), [error, setError] = useState('');
  const range = monthRange(cursor.year, cursor.month);
  useEffect(() => {
    const controller = new AbortController(); setLoading(true); setError(''); setEvents([]);
    const timeout = setTimeout(() => allPages('/occasions', { ...range, search: filters.search, category: filters.category }, controller.signal)
      .then(setEvents).catch(e => { if (e.name !== 'AbortError') setError(e.message); }).finally(() => { if (!controller.signal.aborted) setLoading(false); }), 200);
    return () => { clearTimeout(timeout); controller.abort(); };
  }, [range.from, range.to, filters.search, filters.category, revision]);
  function move(step) { const d = new Date(cursor.year, cursor.month + step, 1); setCursor({ year: d.getFullYear(), month: d.getMonth() }); }
  const minYear = Number(today.slice(0, 4));
  return <section className="panel calendar-panel"><div className="section-heading"><div><p className="eyebrow">A MONTH OF POSSIBILITIES</p><h2>{MONTHS[cursor.month]} {cursor.year}</h2></div><div className="calendar-nav"><button aria-label="Previous month" disabled={cursor.year === minYear && cursor.month === 0} onClick={() => move(-1)}>‹</button><button onClick={() => setCursor({ year: initial.getFullYear(), month: initial.getMonth() })}>This month</button><button aria-label="Next month" disabled={cursor.year === minYear + 5 && cursor.month === 11} onClick={() => move(1)}>›</button></div></div>
    <div className="calendar-filter"><label>Search<input value={filters.search} maxLength="120" placeholder="Find a person or occasion" onChange={e => setFilters({ ...filters, search: e.target.value })}/></label><label>Category<input value={filters.category} maxLength="40" placeholder="All categories" onChange={e => setFilters({ ...filters, category: e.target.value })}/></label></div>
    {loading && <Notice>Loading this month…</Notice>}{error && <Notice error>{error}</Notice>}
    <div className="calendar-scroll"><div className="calendar-grid">{['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'].map(d => <div className="weekday" key={d}>{d}</div>)}{calendarCells(cursor.year, cursor.month).map((day, index) => {
      const date = day ? isoDate(new Date(cursor.year, cursor.month, day, 12)) : '';
      return <div key={index} className={`calendar-day ${day ? '' : 'muted'} ${date === today ? 'is-today' : ''}`}><span className="day-number">{day}</span>{events.filter(e => e.nextDate === date).map(e => <button className={`calendar-event ${e.type.toLowerCase()}`} key={e.id} onClick={() => onEdit(e)} title={`${e.personName} · ${e.title}${e.years == null ? '' : ` · ${e.years} years`}`}>{e.personName}<small>{e.title}{e.years == null ? '' : ` · ${e.years}`}</small></button>)}</div>;
    })}</div></div>
    {!loading && !error && !events.length && <p className="calendar-note">No occasions this month. A fresh page for new memories.</p>}
    <p className="hint">29 February occasions appear on 28 February in non-leap years. All dates use the app's timezone.</p>
  </section>;
}
export function People({ revision, onSaved }) {
  const [page, setPage] = useState(0), [editing, setEditing] = useState(null), [error, setError] = useState(''), [busy, setBusy] = useState(false);
  const resource = useResource(`/people?page=${page}&size=20`, revision);
  useEffect(() => setPage(0), [revision]);
  async function rename(e) {
    e.preventDefault(); setError(''); setBusy(true);
    try { await api(`/people/${editing.id}`, { method: 'PUT', body: { name: new FormData(e.currentTarget).get('name') } }); setEditing(null); onSaved('Person renamed.'); }
    catch (e) { setError(e.message); } finally { setBusy(false); }
  }
  async function remove(person) {
    if (!confirm(`Delete ${person.name} and all their occasions? This cannot be undone.`)) return;
    try { await api(`/people/${person.id}`, { method: 'DELETE' }); onSaved('Person and their occasions deleted.'); }
    catch (e) { setError(e.message); }
  }
  return <section className="panel"><div className="section-heading"><div><p className="eyebrow">YOUR LITTLE CIRCLE</p><h2>The people who matter</h2></div></div><p className="hint">Add people using “Add occasion”. Renaming a person updates all their occasions.</p>
    {error && !editing && <Notice error>{error}</Notice>}{resource.loading && <Notice>Loading people…</Notice>}{resource.error && <Notice error>{resource.error}</Notice>}
    {resource.data?.items.map(p => <div className="person-row" key={p.id}><span className="person-avatar">{p.name.slice(0, 1).toUpperCase()}</span><strong>{p.name}</strong><div className="row-actions"><button className="icon-button" aria-label={`Rename ${p.name}`} onClick={() => { setError(''); setEditing(p); }}><Icon name="edit" size={18}/></button><button className="icon-button danger" aria-label={`Delete ${p.name}`} onClick={() => remove(p)}><Icon name="trash" size={18}/></button></div></div>)}
    {resource.data && !resource.data.items.length && <Empty title="Start with someone special"/>}<Pager data={resource.data} onPage={setPage}/>
    {editing && <Dialog title="Rename person" onClose={() => { if (!busy) setEditing(null); }}><form className="occasion-form" onSubmit={rename}>{error && <Notice error>{error}</Notice>}<label>Name<input name="name" required maxLength="120" defaultValue={editing.name}/></label><div className="dialog-actions"><button type="button" disabled={busy} onClick={() => setEditing(null)}>Cancel</button><button className="primary" disabled={busy}>{busy ? 'Saving…' : 'Save name'}</button></div></form></Dialog>}
  </section>;
}
