const { start, login } = require('./lib');
const fs = require('fs');

(async () => {
  const sfx = Date.now().toString(36).slice(-5);
  const creds = { teacher: `prof_${sfx}`, student: `aluno_${sfx}`, student2: `bia_${sfx}`, pwd: 'Senha@123' };
  fs.writeFileSync(__dirname + '/creds.json', JSON.stringify(creds));
  const { page, step, shot, finish, BASE } = await start('01');

  const register = async (role, username, extra) => {
    await page.goto(`${BASE}/register`);
    await page.getByRole('button', { name: new RegExp(role === 'teacher' ? 'Teacher' : 'Student') }).first().click();
    if (extra) {
      await page.fill('input[name="firstName"]', extra.first);
      await page.fill('input[name="lastName"]', extra.last);
    }
    await page.fill('input[name="email"]', `${username}@exemplo.com`);
    await page.fill('input[name="username"]', username);
    await page.fill('input[name="password"]', creds.pwd);
    await page.fill('input[placeholder="Repeat password"]', creds.pwd);
    await page.click('button[type="submit"]');
    await page.waitForURL(/\/login/, { timeout: 10000 });
  };

  await step('cadastro com senha fraca mostra erro', async () => {
    await page.goto(`${BASE}/register`);
    await page.getByRole('button', { name: /Teacher/ }).first().click();
    await page.fill('input[name="email"]', `fraca_${sfx}@exemplo.com`);
    await page.fill('input[name="username"]', `fraca_${sfx}`);
    await page.fill('input[name="password"]', 'fraca');
    await page.fill('input[placeholder="Repeat password"]', 'fraca');
    await page.click('button[type="submit"]');
    await page.waitForTimeout(1500);
    await shot('senha-fraca');
    if (page.url().includes('/login')) throw new Error('aceitou senha fraca');
  });
  await step('cadastro professor', () => register('teacher', creds.teacher));
  await step('cadastro aluno', () => register('student', creds.student, { first: 'Ana', last: 'Souza' }));
  await step('cadastro aluno 2', () => register('student', creds.student2, { first: 'Bia', last: 'Lima' }));

  await step('login errado mostra erro', async () => {
    await page.goto(`${BASE}/login`);
    await page.fill('input[name="username"]', creds.teacher);
    await page.fill('input[name="password"]', 'Errada@123');
    await page.click('button[type="submit"]');
    await page.getByText(/incorretos/i).first().waitFor({ timeout: 5000 });
  });

  await step('login professor', () => login(page, creds.teacher, creds.pwd));
  const pages = ['dashboard', 'study-plans', 'activities', 'assignments', 'students', 'analytics', 'profile'];
  for (const p of pages) {
    await step(`professor abre ${p}`, async () => {
      const t0 = Date.now();
      await page.goto(`${BASE}/teacher/${p}`);
      await page.waitForLoadState('networkidle');
      const ms = Date.now() - t0;
      await shot(`teacher-${p}`);
      if (ms > 4000) throw new Error(`lento: ${ms}ms`);
    });
  }
  await finish();
})();
