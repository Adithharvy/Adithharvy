import { useEffect, useState } from 'react';
import { allPages, api } from './api.js';
import { MONTHS, validDateParts } from './dates.js';
import { Dialog, Notice } from './components.jsx';

const blank = { personId: '', personName: '', type: 'BIRTHDAY', title: 'Birthday', month: '1', day: '1', year: '', category: 'Friends', notes: '' };
export default function OccasionForm({ item, today, onClose, onSaved }) {
  const [form, setForm] = useState(item ? { ...item, year: item.year ?? '' } : blank);
  const [people, setPeople] = useState([]), [error, setError] = useState(''), [busy, setBusy] = useState(false), [loadingPeople, setLoadingPeople] = useState(true);
  useEffect(() => {
    const controller = new AbortController();
    allPages('/people', {}, controller.signal).then(setPeople)
      .catch(e => { if (e.name !== 'AbortError') setError(e.message); }).finally(() => setLoadingPeople(false));
    return () => controller.abort();
  }, []);
  const change = e => setForm({ ...form, [e.target.name]: e.target.value });
  async function submit(e) {
    e.preventDefault(); setError('');
    if (!validDateParts(form.month, form.day, form.year)) { setError('Choose a valid calendar date. For 29 February with a known year, use a leap year.'); return; }
    if (form.year && `${String(form.year).padStart(4, '0')}-${String(form.month).padStart(2, '0')}-${String(form.day).padStart(2, '0')}` > today) { setError('The original date cannot be in the future. Leave the year blank if unknown.'); return; }
    setBusy(true);
    try {
      const body = { ...form, personId: form.personId || null, personName: form.personId ? null : form.personName.trim(),
        day: Number(form.day), month: Number(form.month), year: form.year === '' ? null : Number(form.year) };
      await api(item ? `/occasions/${item.id}` : '/occasions', { method: item ? 'PUT' : 'POST', body });
      onSaved(item ? 'Occasion updated.' : 'A special day, remembered.');
    } catch (e) { setError(e.message); } finally { setBusy(false); }
  }
  return <Dialog title={item ? 'Edit occasion' : 'Remember a special day'} onClose={() => { if (!busy) onClose(); }}><form onSubmit={submit} className="occasion-form">
    <p className="form-intro">A little thought today. A lovely moment later.</p>{error && <Notice error>{error}</Notice>}
    <label>Person<select name="personId" value={form.personId} onChange={change} disabled={loadingPeople}><option value="">+ Add someone new</option>{people.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}</select></label>
    {!form.personId && <label>Person's name<input name="personName" value={form.personName} onChange={change} required maxLength="120" placeholder="e.g. Maya Thomas"/></label>}
    <div className="form-grid"><label>Occasion<select name="type" value={form.type} onChange={e => setForm({ ...form, type: e.target.value, title: e.target.value === 'BIRTHDAY' ? 'Birthday' : e.target.value === 'ANNIVERSARY' ? 'Anniversary' : '' })}><option value="BIRTHDAY">Birthday</option><option value="ANNIVERSARY">Anniversary</option><option value="CUSTOM">Something else</option></select></label><label>Category<input name="category" list="categories" value={form.category} onChange={change} required maxLength="40"/><datalist id="categories"><option>Family</option><option>Friends</option><option>Work</option><option>Other</option></datalist></label></div>
    <label>Occasion title<input name="title" value={form.title} onChange={change} required maxLength="100" placeholder="e.g. Graduation day"/></label>
    <div className="date-fields"><label>Month<select name="month" value={form.month} onChange={change}>{MONTHS.map((m, i) => <option key={m} value={i + 1}>{m}</option>)}</select></label><label>Day<input name="day" type="number" min="1" max="31" value={form.day} onChange={change} required/></label><label><span>Year <span className="optional">optional</span></span><input name="year" type="number" min="1" max={Number(today.slice(0, 4))} value={form.year} onChange={change} placeholder="Unknown"/></label></div>
    <p className="hint">Repeats every year. Add the original year to show age or years. Leap-day occasions fall on 28 February in non-leap years.</p>
    <label>Notes & gift ideas<textarea name="notes" rows="3" value={form.notes} onChange={change} maxLength="2000" placeholder="A favourite book, a thoughtful gift, a little reminder…"/></label>
    <div className="dialog-actions"><button type="button" disabled={busy} onClick={onClose}>Cancel</button><button className="primary" disabled={busy || loadingPeople}>{busy ? 'Saving…' : 'Save occasion'}</button></div>
  </form></Dialog>;
}
