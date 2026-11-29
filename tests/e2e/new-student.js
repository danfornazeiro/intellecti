// Cria um aluno novo e o inclui em uma nova atribuição do plano "Present Perfect - Semana 1".
const fs = require('fs');
const creds = require('./creds.json');
const API = 'http://localhost:8080/api';

async function call(method, path, body, token) {
  const r = await fetch(API + path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await r.text();
  if (!r.ok) throw new Error(`${method} ${path} -> ${r.status} ${text}`);
  try { return JSON.parse(text); } catch { return text; }
}

(async () => {
  const sfx = Date.now().toString(36).slice(-4);
  const username = `caio_${sfx}`;
  await call('POST', '/auth/register/student', { firstName: 'Caio', lastName: 'Teste', username, email: `${username}@exemplo.com`, password: creds.pwd });
  const { token } = await call('POST', '/auth/login', { username: creds.teacher, password: creds.pwd });
  const plans = await call('GET', '/lessons/get-my-lessons', null, token);
  const students = await call('GET', '/student/get-all', null, token);
  const plan = plans.find((p) => p.title === 'Present Perfect - Semana 1');
  const student = students.find((s) => s.username === username);
  const fmt = (d) => d.toLocaleDateString('pt-BR');
  await call('POST', '/assignment/create', {
    studyPlanId: plan.id, availableAt: fmt(new Date()), dueDate: fmt(new Date(Date.now() + 5 * 86400000)), students: [student.id],
  }, token);
  creds.student3 = username;
  fs.writeFileSync(__dirname + '/creds.json', JSON.stringify(creds));
  console.log('novo aluno', username);
})();
