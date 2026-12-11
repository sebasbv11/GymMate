import { test } from 'node:test';
import assert from 'node:assert/strict';
import { webcrypto } from 'node:crypto';
import { DatabaseSync } from 'node:sqlite';
import { readFileSync } from 'node:fs';
import { handle } from './assistant-worker.mjs';

globalThis.crypto ??= webcrypto;
const encode = value => Buffer.from(JSON.stringify(value)).toString('base64url');

test('verifica la sesión y la app y aplica diez consultas por cuenta y día', async () => {
  const keys = await crypto.subtle.generateKey({ name: 'RSASSA-PKCS1-v1_5', modulusLength: 2048, publicExponent: new Uint8Array([1, 0, 1]), hash: 'SHA-256' }, true, ['sign', 'verify']);
  const jwk = await crypto.subtle.exportKey('jwk', keys.publicKey); jwk.kid = 'test';
  const now = Math.floor(Date.now() / 1000);
  async function token(payload) {
    const unsigned = `${encode({ alg: 'RS256', typ: 'JWT', kid: 'test' })}.${encode({ iat: now, exp: now + 300, ...payload })}`;
    return `${unsigned}.${Buffer.from(await crypto.subtle.sign('RSASSA-PKCS1-v1_5', keys.privateKey, new TextEncoder().encode(unsigned))).toString('base64url')}`;
  }
  const db = new DatabaseSync(':memory:'); db.exec(readFileSync(new URL('./assistant-schema.sql', import.meta.url), 'utf8'));
  const DB = { prepare(sql) { return { bind(...args) { return { async first() { return db.prepare(sql).get(...args); } }; }, async first() { return db.prepare(sql).get(); } }; } };
  const env = { DB, GEMINI_API_KEY: 'test', FIREBASE_PROJECT_ID: 'example', FIREBASE_PROJECT_NUMBER: '123', FIREBASE_APP_ID: 'app' };
  const fetcher = async url => url.includes('jwks') || url.includes('service_accounts') ? Response.json({ keys: [jwk] }) : Response.json({ candidates: [{ content: { parts: [{ text: '{"mensaje":"ok"}' }] } }] });
  const check = await token({ iss: 'https://firebaseappcheck.googleapis.com/123', aud: ['projects/123'], sub: 'app' });
  async function request(uid = 'user', overrides = {}, data = { prompt: 'hola' }) {
    const auth = await token({ iss: 'https://securetoken.google.com/example', aud: 'example', sub: uid, auth_time: now, firebase: { sign_in_provider: 'password' }, ...overrides });
    return new Request('https://example.test/assistant', { method: 'POST', headers: { Authorization: `Bearer ${auth}`, 'X-Firebase-AppCheck': check }, body: JSON.stringify(data) });
  }
  assert.equal((await handle(await request('anon', { firebase: { sign_in_provider: 'anonymous' } }), env, fetcher)).status, 401);
  assert.equal((await handle(await request('expired', { exp: now - 1 }), env, fetcher)).status, 401);
  const unverified = await request('user');
  unverified.headers.set('X-Firebase-AppCheck', 'invalid');
  assert.equal((await handle(unverified, env, fetcher)).status, 401);
  for (let i = 0; i < 10; i++) assert.equal((await handle(await request(), env, fetcher)).status, 200);
  assert.equal((await handle(await request(), env, fetcher)).status, 429);
  assert.equal((await handle(await request('other'), env, fetcher)).status, 200);
  const concurrent = await Promise.all(Array.from({ length: 12 }, async () => handle(await request('parallel'), env, fetcher)));
  assert.equal(concurrent.filter(response => response.status === 200).length, 10);
  assert.equal(concurrent.filter(response => response.status === 429).length, 2);
  let generations = 0;
  const correctingFetcher = async url => {
    if (url.includes('jwks') || url.includes('service_accounts')) return Response.json({ keys: [jwk] });
    const id = ++generations === 1 ? 'incorrecto' : 'flexiones';
    return Response.json({ candidates: [{ content: { parts: [{ text: JSON.stringify({ ejercicios: [{ id }] }) }] } }] });
  };
  const corrected = await handle(await request('correction', {}, { prompt: 'pecho', allowedIds: ['flexiones'] }), env, correctingFetcher);
  assert.equal(corrected.status, 200);
  assert.equal((await corrected.json()).remaining, 9);
  assert.equal(generations, 2);
  db.prepare('INSERT INTO users (uid, enabled) VALUES (?, 0)').run('blocked');
  assert.equal((await handle(await request('blocked'), env, fetcher)).status, 403);
  db.prepare('UPDATE settings SET enabled = 0 WHERE id = 1').run();
  assert.equal((await handle(await request('new'), env, fetcher)).status, 403);
  db.close();
});
