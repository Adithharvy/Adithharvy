import { useState } from 'react';
import { api } from './api.js';
import { Dialog, Icon, Notice } from './components.jsx';
export default function ImportDialog({ onClose, onSaved }) {
  const [file, setFile] = useState(null), [error, setError] = useState(''), [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault(); setError('');
    if (!file || file.size > 1000000) { setError('Choose a nonempty CSV smaller than 1 MB.'); return; }
    setBusy(true);
    try {
      const data = new FormData(); data.append('file', file);
      const result = await api('/occasions/import', { method: 'POST', body: data });
      onSaved(`${result.imported} occasions imported.`);
    } catch (e) { setError(e.message); } finally { setBusy(false); }
  }
  return <Dialog title="Bring your occasions along" onClose={() => { if (!busy) onClose(); }}><form onSubmit={submit} className="occasion-form">
    <p>Import up to 500 occasions from a UTF-8 CSV. Every row is checked before anything is saved.</p>
    <a className="download-link" href="/sample-occasions.csv" download>Download example CSV <Icon name="arrow" size={14}/></a>
    <p className="hint">Headers: name, type, title, date, category, notes.<br/>Types: BIRTHDAY, ANNIVERSARY, CUSTOM.<br/>Dates: 2001-04-18 or --04-18 when the year is unknown.</p>
    <Notice>Matching names reuse an existing person. Re-importing adds occasions again; it does not replace them.</Notice>
    {error && <Notice error>{error}</Notice>}
    <label className="file-input">Choose CSV<input type="file" accept=".csv,text/csv" required onChange={e => setFile(e.target.files[0])}/></label>
    <div className="dialog-actions"><button type="button" disabled={busy} onClick={onClose}>Cancel</button><button className="primary" disabled={busy || !file}>{busy ? 'Importing…' : 'Import occasions'}</button></div>
  </form></Dialog>;
}
