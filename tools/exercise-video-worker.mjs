const cryptoApi = globalThis.crypto;
export const IDS = Object.freeze({
  'dominada-asistida-maquina': 'Band_Assisted_Pull-Up',
  'wger-46': 'Barbell_Walking_Lunge',
  'pullover-barra': 'Bent-Arm_Barbell_Pullover',
  'elevaciones-posteriores-pie': 'Dumbbell_Rear_Delt_Fly',
  'dominada-negativa': 'Negative_Pull-Up',
  'dominada-neutra': 'Neutral_Grip_Pull-Up',
  'sentadilla-salto': 'Jump_Squat', 'rodillas-altas': 'High_Knees',
  'buenos-dias-barra': 'Good_Morning', 'abdominal-inverso': 'Reverse_Crunch',
  'encogimiento-mancuernas': 'Dumbbell_Shrug', 'caminata-granjero': 'Farmers_Walk',
  'remo-invertido': 'Inverted_Row', 'apertura-banda': 'Band_Pull_Apart',
  'peso-muerto-unilateral-pesa-rusa': 'Kettlebell_Single_Leg_Deadlift', 'correr-cinta': 'Running_Treadmill', 'remo-ergometro': 'Rowing_Stationary',
  'press-militar-barra': 'Standing_Military_Press', 'salto-cuerda': 'Rope_Jumping', 'peso-muerto-sumo': 'Sumo_Deadlift', 'flexiones-inclinadas': 'Incline_Push-Up',
  'sentadilla-barra-espalda': 'Barbell_Back_Squat', 'gemelos-barra': 'Standing_Barbell_Calf_Raise',
  'sentadilla-bulgara': 'Bulgarian_Split_Squat', 'cuerdas-ondulacion': 'Battle_Rope_Alternating_Waves', 'abdominal-bicicleta': 'Bicycle_Crunch',
  'triceps-polea': 'Triceps_Pushdown', 'extension-piernas': 'Leg_Extensions',
  'jalon-ancho': 'Wide-Grip_Lat_Pulldown', 'elevacion-lateral-polea': 'Cable_Single_Arm_Lateral_Raise',
  'plancha-lateral': 'Side_Plank', 'salto-cajon': 'Box_Jumps',
  'subida-cajon-mancuernas': 'Dumbbell_Step_Ups', 'press-suelo-mancuernas': 'Dumbbell_Floor_Press',
  'curl-femoral-acostado': 'Lying_Leg_Curls', 'peso-muerto-rumano': 'Romanian_Deadlift',
  'zancada-inversa-pesas-rusas': 'Kettlebell_Reverse_Lunge', 'press-inclinado-mancuernas': 'Incline_Dumbbell_Press', 'prensa-piernas': 'Leg_Press', 'curl-sentado': 'Seated_Dumbbell_Curl',
  'gemelos-mancuernas': 'Dumbbell_Calf_Raise', 'remo-polea-sentado': 'Seated_Cable_Rows', 'sentadilla-goblet-kettlebell': 'Kettlebell_Goblet_Squat',
  curl: 'Dumbbell_Alternate_Bicep_Curl', sentadilla: 'Bodyweight_Squat', flexiones: 'Pushups', plancha: 'Plank', press: 'Dumbbell_Shoulder_Press',
  remo: 'One-Arm_Dumbbell_Row', 'wger-75': 'Dumbbell_Bench_Press',
  'wger-91': 'Barbell_Curl', 'wger-348': 'Side_Lateral_Raise',
  'wger-205': 'Dumbbell_Lunges', 'wger-294': 'Barbell_Hip_Thrust',
  'wger-132': 'Burpee', 'wger-272': 'Hammer_Curls',
  'wger-20': 'Arnold_Dumbbell_Press',
  'wger-43': 'Barbell_Hack_Squat',
  'wger-73': 'Barbell_Bench_Press_-_Medium_Grip',
  'wger-76': 'Barbell_Close_Grip_Bench_Press',
  'wger-83': 'Bent_Over_Barbell_Row',
  'wger-94': 'EZ-Bar_Curl',
  'wger-172': 'Ab_Crunch_Machine',
  'wger-173': 'Cable_Crunch',
  'wger-177': 'Bicycling_Stationary',
  'wger-178': 'Dead_Bug',
  'wger-186': 'Decline_Dumbbell_Bench_Press',
  'wger-202': 'Concentration_Curls',
  'wger-204': 'Incline_Dumbbell_Curl',
  'wger-211': 'Dumbbell_One-Arm_Triceps_Extension',
  'wger-222': 'Face_Pull',
  'wger-257': 'Barbell_Front_Squat',
  'wger-265': 'Glute_Bridge',
  'wger-283': 'Hanging_Leg_Raise',
  'wger-320': 'Jumping_Jacks',
  'wger-331': 'Kettlebell_Swings',
  'wger-246': 'EZ-Bar_Skullcrusher',
  'wger-41': 'Barbell_Ab_Rollout_-_On_Knees',
  'wger-81': 'Bent_Over_Two-Dumbbell_Row',
  'wger-129': 'Machine_Chest_Press',
  'wger-135': 'Butterfly',
  'wger-137': 'Butterfly',
  'wger-165': 'Exercise_Ball_Crunch',
  'wger-167': 'Crunches',
  'wger-171': 'Decline_Crunch',
  'wger-194': 'Parallel_Bar_Dip',
  'wger-197': 'Bench_Dips',
  'wger-237': 'Cable_Crossover',
  'wger-256': 'Front_Dumbbell_Raise',
  'wger-275': 'Cable_Hammer_Curls_-_Rope_Attachment',
  'wger-285': 'Tuck_Jumps',
  'wger-301': 'Hyperextensions_Back_Extensions',
  'wger-310': 'Dumbbell_Incline_Row',
  'wger-323': 'Cable_Chest_Fly',
  'wger-184': 'Conventional_Deadlift', 'wger-185': 'Decline_Barbell_Bench_Press', 'wger-308': 'Dumbbell_Incline_Chest_Fly'
});
const decode = value => JSON.parse(new TextDecoder().decode(Uint8Array.from(atob(value.replace(/-/g, '+').replace(/_/g, '/')), c => c.charCodeAt(0))));
const error = (status, message) => Response.json({ error: message }, { status, headers: { 'Cache-Control': 'no-store' } });
async function authenticate(request, project, fetcher) {
  const match = /^Bearer ([A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+)$/.exec(request.headers.get('Authorization') || '');
  if (!match) { console.log('auth: cabecera invalida'); return false; }
  let stage = 'lectura';
  try {
    const [header, payload, signature] = match[1].split('.');
    const h = decode(header), p = decode(payload), now = Math.floor(Date.now() / 1000);
    if (h.alg !== 'RS256' || !h.kid || p.aud !== project || p.iss !== `https://securetoken.google.com/${project}` || typeof p.sub !== 'string' || !p.sub || p.sub.length > 128 || !Number.isFinite(p.exp) || p.exp <= now || !Number.isFinite(p.iat) || p.iat > now || !Number.isFinite(p.auth_time) || p.auth_time > now) { console.log('auth: campos invalidos'); return false; }
    stage = 'certificados';
    const response = await fetcher('https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com');
    if (!response.ok) { console.log('auth: certificados HTTP', response.status); return false; }
    stage = 'lectura de certificados';
    const key = (await response.json()).keys.find(k => k.kid === h.kid);
    if (!key) { console.log('auth: certificado no encontrado'); return false; }
    stage = 'importar certificado';
    const imported = await cryptoApi.subtle.importKey('jwk', key, { name: 'RSASSA-PKCS1-v1_5', hash: 'SHA-256' }, false, ['verify']);
    const bytes = Uint8Array.from(atob(signature.replace(/-/g, '+').replace(/_/g, '/')), c => c.charCodeAt(0));
    stage = 'verificar firma';
    const verified = await cryptoApi.subtle.verify('RSASSA-PKCS1-v1_5', imported, bytes, new TextEncoder().encode(`${header}.${payload}`));
    if (!verified) console.log('auth: firma invalida');
    return verified;
  } catch (err) { console.log('auth: error de verificacion', stage, err.name); return false; }
}
export async function handle(request, env, fetcher = fetch) {
  if (request.method !== 'GET') return error(405, 'Método no permitido');
  const url = new URL(request.url), id = url.pathname.slice(1);
  if (!Object.hasOwn(IDS, id) || url.search) return error(404, 'Ejercicio no disponible');
  if (!env.EXERCISE_API_KEY || !env.FIREBASE_PROJECT_ID) return error(503, 'Servicio no configurado');
  if (!await authenticate(request, env.FIREBASE_PROJECT_ID, fetcher)) { console.log('video: autenticacion rechazada'); return error(401, 'Inicia sesión'); }
  try {
    const cache = globalThis.caches?.default;
    const cacheKey = new Request(`${url.origin}/cache/${encodeURIComponent(id)}`);
    const cached = cache ? await cache.match(cacheKey).catch(() => undefined) : undefined;
    if (cached) {
      const response = new Response(cached.body, cached);
      response.headers.set('Cache-Control', 'private, no-store');
      return response;
    }
    const upstream = await fetcher(`https://api.exerciseapi.dev/v1/exercises/${encodeURIComponent(IDS[id])}`, { headers: { 'X-API-Key': env.EXERCISE_API_KEY } });
    console.log('video: proveedor HTTP', upstream.status);
    if (upstream.status === 429) return error(429, 'Límite de consultas alcanzado');
    if (!upstream.ok) return error(502, 'Servicio de videos no disponible');
    const data = (await upstream.json()).data;
    const video = data?.videos?.find(v => { try { const u = new URL(v.url); return u.protocol === 'https:' && u.hostname === 'cdn.exerciseapi.dev'; } catch { return false; } });
    if (!video) return error(404, 'Video no disponible');
    const response = Response.json({ url: video.url, generatedAt: video.generatedAt ?? null }, { headers: { 'Cache-Control': 'public, max-age=86400' } });
    if (cache) await cache.put(cacheKey, response.clone()).catch(() => {});
    response.headers.set('Cache-Control', 'private, no-store');
    return response;
  } catch { console.log('video: fallo al consultar proveedor'); return error(502, 'Servicio de videos no disponible'); }
}
export default { fetch(request, env) { return handle(request, env); } };
