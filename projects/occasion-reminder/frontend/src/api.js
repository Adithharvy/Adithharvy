const SESSION_KEY = 'occasio.session';
export function readSession() {
  try {
    const session = JSON.parse(localStorage.getItem(SESSION_KEY));
    return session && typeof session.token === 'string' && typeof session.email === 'string' ? session : null;
  } catch { return null; }
}
export function saveSession(session) {
  if (session) localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  else localStorage.removeItem(SESSION_KEY);
}
export async function api(path, { method = 'GET', body, signal } = {}) {
  const session = readSession();
  const multipart = body instanceof FormData;
  const response = await fetch(`/api${path}`, {
    method, signal, headers: {
      ...(body && !multipart ? { 'Content-Type': 'application/json' } : {}),
      ...(session ? { Authorization: `Bearer ${session.token}` } : {}),
    }, body: body ? (multipart ? body : JSON.stringify(body)) : undefined,
  });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    if (response.status === 401 && session && !path.startsWith('/auth/')) {
      saveSession(null); window.dispatchEvent(new Event('session-expired'));
    }
    const detail = data?.fields ? Object.values(data.fields).join(' · ') : '';
    throw new Error(detail || data?.message || `Request failed (${response.status}). Please try again.`);
  }
  return data;
}
export function query(values) {
  return new URLSearchParams(Object.entries(values).filter(([, v]) => v !== '' && v !== undefined && v !== null)).toString();
}
export async function allPages(path, params = {}, signal) {
  const first = await api(`${path}?${query({ ...params, size: 100, page: 0 })}`, { signal });
  const items = [...first.items];
  // Load sequentially to avoid flooding the server on large accounts.
  for (let page = 1; page < first.totalPages; page++) {
    const next = await api(`${path}?${query({ ...params, size: 100, page })}`, { signal });
    items.push(...next.items);
  }
  return items;
}
