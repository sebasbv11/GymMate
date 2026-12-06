import { test } from 'node:test';
import assert from 'node:assert/strict';
import worker, { handle, IDS } from './exercise-video-worker.mjs';
const env = { EXERCISE_API_KEY: 'test-only', FIREBASE_PROJECT_ID: 'gymmate-jsbv99' };
test('rechaza anónimos y solicitudes fuera del catálogo sin consultar servicios', async () => {
  let calls = 0; const fetcher = () => { calls++; throw new Error('unexpected'); };
  assert.equal((await handle(new Request('https://example.test/sentadilla'), env, fetcher)).status, 401);
  assert.equal((await handle(new Request('https://example.test/no-existe'), env, fetcher)).status, 404);
  assert.equal((await handle(new Request('https://example.test/sentadilla?x=1'), env, fetcher)).status, 404);
  assert.equal(calls, 0);
});
test('no habilita una clave o proyecto faltantes', async () => {
  assert.equal((await handle(new Request('https://example.test/plancha'), {}, () => { throw new Error('unexpected'); })).status, 503);
});
import { webcrypto } from 'node:crypto';
const encode = value => Buffer.from(JSON.stringify(value)).toString('base64url');
test('valida firma Firebase y limita el video a los dominios permitidos', async () => {
  const keys = await webcrypto.subtle.generateKey({ name: 'RSASSA-PKCS1-v1_5', modulusLength: 2048, publicExponent: new Uint8Array([1, 0, 1]), hash: 'SHA-256' }, true, ['sign', 'verify']);
  const jwk = await webcrypto.subtle.exportKey('jwk', keys.publicKey); jwk.kid = 'test';
  const now = Math.floor(Date.now() / 1000);
  async function token(payload) {
    const unsigned = `${encode({ alg: 'RS256', kid: 'test' })}.${encode(payload)}`;
    const signature = await webcrypto.subtle.sign('RSASSA-PKCS1-v1_5', keys.privateKey, new TextEncoder().encode(unsigned));
    return `${unsigned}.${Buffer.from(signature).toString('base64url')}`;
  }
  const claims = { aud: env.FIREBASE_PROJECT_ID, iss: `https://securetoken.google.com/${env.FIREBASE_PROJECT_ID}`, sub: 'user', exp: now + 60, iat: now, auth_time: now };
  let apiCalls = 0;
  const fetcher = async url => {
    if (url.startsWith('https://www.googleapis.com/')) return Response.json({ keys: [jwk] });
    apiCalls++; return Response.json({ data: { videos: [{ url: 'https://cdn.exerciseapi.dev/v1/demo.mp4' }] } });
  };
  const request = async claims => new Request('https://example.test/sentadilla', { headers: { Authorization: `Bearer ${await token(claims)}` } });
  const response = await handle(await request(claims), env, fetcher);
  assert.equal(response.status, 200);
  assert.equal((await response.json()).url, 'https://cdn.exerciseapi.dev/v1/demo.mp4');
  const originalFetch = globalThis.fetch;
  try {
    globalThis.fetch = fetcher;
    const fromRuntime = await worker.fetch(await request(claims), env, { waitUntil() {} });
    assert.equal(fromRuntime.status, 200);
  } finally { globalThis.fetch = originalFetch; }
  assert.equal((await handle(await request({ ...claims, exp: now - 1 }), env, fetcher)).status, 401);
  assert.equal((await handle(await request({ ...claims, auth_time: undefined }), env, fetcher)).status, 401);
  assert.equal(apiCalls, 2);
  const limited = async url => url.startsWith('https://www.googleapis.com/')
    ? Response.json({ keys: [jwk] }) : new Response('', { status: 429 });
  assert.equal((await handle(await request(claims), env, limited)).status, 429);
  const invalidUrl = async url => url.startsWith('https://www.googleapis.com/')
    ? Response.json({ keys: [jwk] }) : Response.json({ data: { videos: [{ url: 'https://evil.example/video.mp4' }] } });
  assert.equal((await handle(await request(claims), env, invalidUrl)).status, 404);
  const unavailable = async url => {
    if (url.startsWith('https://www.googleapis.com/')) return Response.json({ keys: [jwk] });
    throw new Error('network unavailable');
  };
  assert.equal((await handle(await request(claims), env, unavailable)).status, 502);
});


test('el catálogo Android coincide con los IDs permitidos por el servicio', async () => {
  const { readFile } = await import('node:fs/promises');
  const source = await readFile(new URL('../app/src/main/java/com/jsbv99/gymmate/ui/screens/exercises/ExercisesViewModel.kt', import.meta.url), 'utf8');
  const ids = source.match(/private val reviewedVideos = setOf\(([^)]*)\)/)[1];
  assert.deepEqual([...ids.matchAll(/"([^"]+)"/g)].map(match => match[1]).sort(), Object.keys(IDS).sort());
});
