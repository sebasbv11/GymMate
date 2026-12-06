const base = 'http://127.0.0.1:8080/v1/projects/demo-gymmate/databases/(default)/documents/users/';
const token = uid => [Buffer.from('{"alg":"none","typ":"JWT"}').toString('base64url'), Buffer.from(JSON.stringify({sub:uid,user_id:uid,aud:'demo-gymmate',iss:'https://securetoken.google.com/demo-gymmate',iat:1700000000,exp:4102444800})).toString('base64url'), ''].join('.');
async function check(name, method, path, uid, expected, body) {
  const headers = {'Content-Type':'application/json'};
  if (uid) headers.Authorization = `Bearer ${token(uid)}`;
  const r = await fetch(base + path, {method,headers,body:body && JSON.stringify(body)});
  if (r.status !== expected) throw Error(`${name}: ${r.status}, expected ${expected} ${await r.text()}`);
  console.log(`${name}: OK`);
}
const valid = {fields:{data:{stringValue:'{}'}}};
(async () => {
  await check('owner creates', 'PATCH', 'alice/routines/personal', 'alice', 200, valid);
  await check('owner reads', 'GET', 'alice/routines/personal', 'alice', 200);
  await check('owner lists', 'GET', 'alice/routines', 'alice', 200);
  await check('anonymous cannot list', 'GET', 'alice/routines', null, 403);
  await check('other cannot create', 'PATCH', 'alice/routines/other', 'bob', 403, valid);
  await check('other cannot update', 'PATCH', 'alice/routines/personal', 'bob', 403, valid);
  await check('invalid update denied', 'PATCH', 'alice/routines/personal', 'alice', 403, {fields:{data:{integerValue:'123'}}});
  await check('oversized update denied', 'PATCH', 'alice/routines/personal', 'alice', 403, {fields:{data:{stringValue:'x'.repeat(100001)}}});
  await check('other cannot read', 'GET', 'alice/routines/personal', 'bob', 403);
  await check('anonymous cannot read', 'GET', 'alice/routines/personal', null, 403);
  await check('other cannot delete', 'DELETE', 'alice/routines/personal', 'bob', 403);
  await check('owner deletes personal', 'DELETE', 'alice/routines/personal', 'alice', 200);
  await check('owner creates example override', 'PATCH', 'alice/routines/piernas', 'alice', 200, valid);
  await check('example protected', 'DELETE', 'alice/routines/piernas', 'alice', 403);
  await check('session protected', 'DELETE', 'alice/sessions/test', 'alice', 403);
  await check('invalid write denied', 'PATCH', 'alice/routines/invalid', 'alice', 403, {fields:{data:{integerValue:'123'}}});
})().catch(e => {console.error(e.message); process.exitCode = 1});
