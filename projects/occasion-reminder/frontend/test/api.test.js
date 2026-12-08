import test, { beforeEach } from 'node:test';
import assert from 'node:assert/strict';
import { api, query, readSession, saveSession } from '../src/api.js';

let storage, expired;
beforeEach(() => {
  storage = new Map(); expired = false;
  globalThis.localStorage = { getItem: k => storage.get(k) ?? null, setItem: (k, v) => storage.set(k, v), removeItem: k => storage.delete(k) };
  globalThis.window = { dispatchEvent: event => { expired = event.type === 'session-expired'; } };
});
test('session can be restored after a refresh and malformed storage is ignored', () => {
  saveSession({ token: 'test-token', email: 'test@example.com' });
  assert.equal(readSession().email, 'test@example.com');
  storage.set('occasio.session', '{broken'); assert.equal(readSession(), null);
});
test('private requests send bearer credentials and a 401 clears the session', async () => {
  saveSession({ token: 'test-token', email: 'test@example.com' });
  globalThis.fetch = async (url, options) => {
    assert.equal(options.headers.Authorization, 'Bearer test-token');
    return new Response(JSON.stringify({ message: 'Please log in again.' }), { status: 401 });
  };
  await assert.rejects(api('/occasions'), /Please log in again/);
  assert.equal(readSession(), null); assert.equal(expired, true);
});
test('204 delete does not try to parse JSON', async () => {
  globalThis.fetch = async () => new Response(null, { status: 204 });
  assert.equal(await api('/occasions/test', { method: 'DELETE' }), null);
});
test('validation errors are visible and literal search input is encoded', async () => {
  globalThis.fetch = async () => new Response(JSON.stringify({ message: 'Invalid input', fields: { title: 'must not be blank' } }), { status: 400 });
  await assert.rejects(api('/occasions'), /must not be blank/);
  assert.equal(new URLSearchParams(query({ search: 'Maya & Asha', month: '', page: 0 })).get('search'), 'Maya & Asha');
});
