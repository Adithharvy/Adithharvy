import { useEffect, useRef } from 'react';
import { formatDate } from './dates.js';

export function Icon({ name, size = 20 }) {
  const paths = {
    grid: <><rect x="3" y="3" width="7" height="7" rx="2"/><rect x="14" y="3" width="7" height="7" rx="2"/><rect x="3" y="14" width="7" height="7" rx="2"/><rect x="14" y="14" width="7" height="7" rx="2"/></>,
    calendar: <><rect x="3" y="5" width="18" height="16" rx="3"/><path d="M16 3v4M8 3v4M3 11h18M8 15h2M14 15h2"/></>,
    gift: <><rect x="3" y="8" width="18" height="4" rx="1"/><path d="M5 12v9h14v-9M12 8v13"/><path d="M12 8C4 8 5 1 9 3c2 1 3 5 3 5Zm0 0c8 0 7-7 3-5-2 1-3 5-3 5Z"/></>,
    people: <><circle cx="9" cy="7" r="3"/><path d="M3 21v-3a6 6 0 0 1 12 0v3M16 4a3 3 0 0 1 0 6M18 14a5 5 0 0 1 3 5v2"/></>,
    plus: <path d="M12 5v14M5 12h14"/>, search: <><circle cx="10" cy="10" r="6"/><path d="m15 15 5 5"/></>,
    arrow: <path d="m9 5 7 7-7 7"/>, edit: <><path d="m15 4 5 5M4 20l5-1L21 7a2 2 0 0 0-4-4L5 15l-1 5Z"/></>,
    trash: <><path d="M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7M14 10v7"/></>,
    upload: <><path d="M12 16V3m-5 5 5-5 5 5M4 16v5h16v-5"/></>,
    close: <path d="m6 6 12 12M6 18 18 6"/>, logout: <><path d="M9 4H4v16h5M10 12h11m-4-4 4 4-4 4"/></>,
    heart: <path d="M20 4c-3-3-7-1-8 2-1-3-5-5-8-2-4 4 1 10 8 16 7-6 12-12 8-16Z"/>,
  };
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.65" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name] || paths.gift}</svg>;
}
export function Notice({ children, error = false }) { return <div className={`notice ${error ? 'error' : ''}`} role={error ? 'alert' : 'status'}>{children}</div>; }
export function Empty({ title = 'A little room for something special', children }) {
  return <div className="empty"><span className="empty-icon"><Icon name="gift" size={30}/></span><h3>{title}</h3><p>{children || 'Add an occasion and give a future moment a place here.'}</p></div>;
}
export function Dialog({ title, children, onClose }) {
  const ref = useRef(null);
  useEffect(() => { ref.current.showModal(); }, []);
  return <dialog ref={ref} onCancel={e => { e.preventDefault(); onClose(); }} onClick={e => { if (e.target === ref.current) onClose(); }} aria-labelledby="dialog-title">
    <div className="dialog-head"><h2 id="dialog-title">{title}</h2><button type="button" className="icon-button" aria-label="Close dialog" onClick={onClose}><Icon name="close"/></button></div>{children}
  </dialog>;
}
export function Pager({ data, onPage }) {
  if (!data || data.totalPages < 2) return null;
  return <div className="pager"><span>{data.totalElements} occasions · Page {data.page + 1} of {data.totalPages}</span><div><button disabled={data.page === 0} onClick={() => onPage(data.page - 1)}>Previous</button><button disabled={data.page + 1 >= data.totalPages} onClick={() => onPage(data.page + 1)}>Next</button></div></div>;
}
export function OccasionRow({ item, onEdit, onDelete }) {
  const color = item.type === 'BIRTHDAY' ? 'peach' : item.type === 'ANNIVERSARY' ? 'lavender' : 'sage';
  const years = item.years == null ? '' : item.type === 'BIRTHDAY' ? `Turns ${item.years}` : `${item.years} years`;
  return <article className="occasion-row">
    <div className={`date-tile ${color}`}><span>{formatDate(item.nextDate, { month: 'short' })}</span><strong>{formatDate(item.nextDate, { day: 'numeric' })}</strong></div>
    <div className="row-main"><h3>{item.personName}<span className="category">{item.category}</span></h3><p>{item.title}{years && ` · ${years}`}</p>{item.notes && <p className="notes">{item.notes}</p>}</div>
    <span className={`countdown ${item.daysUntil === 0 ? 'now' : ''}`}>{item.daysUntil === 0 ? 'Today' : item.daysUntil === 1 ? 'Tomorrow' : item.daysUntil < 0 ? 'Past' : `In ${item.daysUntil} days`}</span>
    <div className="row-actions"><button className="icon-button" aria-label={`Edit ${item.personName}'s ${item.title}`} onClick={() => onEdit(item)}><Icon name="edit" size={17}/></button><button className="icon-button danger" aria-label={`Delete ${item.personName}'s ${item.title}`} onClick={() => onDelete(item)}><Icon name="trash" size={17}/></button></div>
  </article>;
}
