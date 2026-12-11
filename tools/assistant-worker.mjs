const MAX_PROMPT_BYTES = 160_000;
const error = (status, message) => Response.json({ error: message }, { status, headers: { 'Cache-Control': 'no-store' } });
const decode = s => JSON.parse(new TextDecoder().decode(Uint8Array.from(atob(s.replace(/-/g, '+').replace(/_/g, '/')), c => c.charCodeAt(0))));

export async function verifyJwt(token, { issuer, audience, jwksUrl, subject, isUser }, fetcher = fetch) {
  try {
    if (!/^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$/.test(token)) return null;
    const [headerPart, payloadPart, signature] = token.split('.');
    const header = decode(headerPart), payload = decode(payloadPart), now = Math.floor(Date.now() / 1000);
    if (header.alg !== 'RS256' || header.typ !== 'JWT' || typeof header.kid !== 'string') return null;
    if (payload.iss !== issuer || !Number.isFinite(payload.exp) || payload.exp <= now || !Number.isFinite(payload.iat) || payload.iat > now + 60) return null;
    if (!(Array.isArray(payload.aud) ? payload.aud.includes(audience) : payload.aud === audience)) return null;
    if (typeof payload.sub !== 'string' || !payload.sub || payload.sub.length > 128 || (subject && payload.sub !== subject)) return null;
    if (isUser && (!Number.isFinite(payload.auth_time) || payload.auth_time > now + 60 || typeof payload.firebase?.sign_in_provider !== 'string' || payload.firebase.sign_in_provider === 'anonymous')) return null;
    const response = await fetcher(jwksUrl);
    if (!response.ok) return null;
    const key = (await response.json()).keys?.find(item => item.kid === header.kid);
    if (!key) return null;
    const imported = await crypto.subtle.importKey('jwk', key, { name: 'RSASSA-PKCS1-v1_5', hash: 'SHA-256' }, false, ['verify']);
    const bytes = Uint8Array.from(atob(signature.replace(/-/g, '+').replace(/_/g, '/')), c => c.charCodeAt(0));
    return await crypto.subtle.verify('RSASSA-PKCS1-v1_5', imported, bytes, new TextEncoder().encode(`${headerPart}.${payloadPart}`)) ? payload : null;
  } catch { return null; }
}

export async function handle(request, env, fetcher = fetch) {
  if (request.method !== 'POST' || new URL(request.url).pathname !== '/assistant') return error(404, 'No disponible.');
  if (!env.DB || !env.GEMINI_API_KEY || !env.FIREBASE_PROJECT_ID || !env.FIREBASE_PROJECT_NUMBER || !env.FIREBASE_APP_ID) return error(503, 'Servicio no configurado.');
  const auth = /^Bearer ([A-Za-z0-9_.-]+)$/.exec(request.headers.get('Authorization') || '');
  const check = request.headers.get('X-Firebase-AppCheck') || '';
  if (!auth || !check) return error(401, 'Inicia sesión y verifica la aplicación.');
  const [user, app] = await Promise.all([
    verifyJwt(auth[1], { issuer: `https://securetoken.google.com/${env.FIREBASE_PROJECT_ID}`, audience: env.FIREBASE_PROJECT_ID, jwksUrl: 'https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com', isUser: true }, fetcher),
    verifyJwt(check, { issuer: `https://firebaseappcheck.googleapis.com/${env.FIREBASE_PROJECT_NUMBER}`, audience: `projects/${env.FIREBASE_PROJECT_NUMBER}`, subject: env.FIREBASE_APP_ID, jwksUrl: 'https://firebaseappcheck.googleapis.com/v1/jwks' }, fetcher)
  ]);
  if (!user || !app) return error(401, 'No se pudo verificar la sesión o la aplicación.');
  let payload;
  try {
    if (Number(request.headers.get('Content-Length') || 0) > MAX_PROMPT_BYTES) return error(413, 'Mensaje demasiado largo.');
    const body = await request.text();
    if (new TextEncoder().encode(body).length > MAX_PROMPT_BYTES) return error(413, 'Mensaje demasiado largo.');
    payload = JSON.parse(body);
    if (typeof payload.prompt !== 'string' || !payload.prompt.trim() || Object.keys(payload).some(key => !['prompt', 'allowedIds'].includes(key))) return error(400, 'Solicitud inválida.');
    if (payload.allowedIds !== undefined && (!Array.isArray(payload.allowedIds) || payload.allowedIds.length > 500 || payload.allowedIds.some(id => typeof id !== 'string' || id.length > 100))) return error(400, 'Solicitud inválida.');
  } catch { return error(400, 'Solicitud inválida.'); }
  // Ecuador continental: el contador cambia a medianoche UTC-5.
  const day = new Date(Date.now() - 5 * 60 * 60 * 1000).toISOString().slice(0, 10);
  try {
    const consumed = await env.DB.prepare(`INSERT INTO usage (uid, day, used)
      SELECT ?, ?, 1 WHERE COALESCE((SELECT enabled FROM settings WHERE id = 1), 0) = 1
      AND COALESCE((SELECT enabled FROM users WHERE uid = ?), 1) = 1
      ON CONFLICT(uid, day) DO UPDATE SET used = usage.used + 1
      WHERE usage.used < 10 AND COALESCE((SELECT enabled FROM settings WHERE id = 1), 0) = 1
      AND COALESCE((SELECT enabled FROM users WHERE uid = ?), 1) = 1 RETURNING used`)
      .bind(user.sub, day, user.sub, user.sub).first();
    if (!consumed) {
      const settings = await env.DB.prepare('SELECT enabled FROM settings WHERE id = 1').first();
      const account = await env.DB.prepare('SELECT enabled FROM users WHERE uid = ?').bind(user.sub).first();
      if (!settings?.enabled || account?.enabled === 0) return error(403, 'El asistente no está disponible para esta cuenta.');
      return error(429, 'Alcanzaste las 10 consultas de hoy. Vuelve mañana.');
    }
    async function generate(prompt) {
      const response = await fetcher('https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent', {
        method: 'POST', headers: { 'Content-Type': 'application/json', 'x-goog-api-key': env.GEMINI_API_KEY },
        body: JSON.stringify({ contents: [{ parts: [{ text: prompt }] }], generationConfig: { responseMimeType: 'application/json' } })
      });
      if (!response.ok) return null;
      const data = await response.json();
      return data.candidates?.[0]?.content?.parts?.map(part => part.text || '').join('') || null;
    }
    function matches(text) {
      if (!payload.allowedIds?.length) return true;
      try { const items = JSON.parse(text).ejercicios; return Array.isArray(items) && items.every(item => payload.allowedIds.includes(item.id)); }
      catch { return false; }
    }
    let text = await generate(payload.prompt);
    if (!text) return error(503, 'La IA no está disponible. Inténtalo más tarde.');
    if (!matches(text)) {
      text = await generate(`${payload.prompt}\nLa propuesta anterior no coincidía con el grupo solicitado. Usa exclusivamente estos IDs para la rutina: ${payload.allowedIds.join(', ')}. Si no hay opciones adecuadas, responde sin rutina y explica el motivo.`);
      if (!text || !matches(text)) return error(422, 'No pude preparar una rutina para ese grupo. Inténtalo de nuevo o indica tu equipo.');
    }
    return Response.json({ text, remaining: 10 - consumed.used }, { headers: { 'Cache-Control': 'no-store' } });
  } catch { return error(503, 'El servicio no está disponible. Inténtalo más tarde.'); }
}

export default { fetch(request, env) { return handle(request, env); } };
