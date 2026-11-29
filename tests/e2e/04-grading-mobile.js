const { start, login } = require('./lib');
const creds = require('./creds.json');

(async () => {
  {
    const { page, step, shot, finish, BASE } = await start('04');
    await step('login professor', () => login(page, creds.teacher, creds.pwd));
    await step('dashboard mostra entrega aguardando correção', async () => {
      await page.getByText('Aguardando correção').first().waitFor({ timeout: 8000 });
      await page.waitForLoadState('networkidle');
      await shot('dashboard-with-data');
    });
    await step('corrige exercício de escrita', async () => {
      await page.goto(`${BASE}/teacher/activities`);
      await page.getByRole('button', { name: 'Abrir pasta' }).first().click();
      await page.locator('li', { hasText: 'Present Perfect Exercise' }).getByTitle('Entregas').click();
      await page.getByText('Caio Teste').first().waitFor({ timeout: 8000 });
      const card = page.locator('div.bg-white.rounded-2xl', { hasText: 'Caio Teste' }).first();
      await card.locator('input[type="number"]').fill('18');
      await card.getByPlaceholder('Comentário para o aluno').fill('Muito bom! Cuidado com o "never".');
      await card.getByRole('button', { name: /Corrigir|Atualizar/ }).click();
      await page.getByText('Nota salva.').waitFor({ timeout: 8000 });
      await shot('grading');
      await page.getByLabel('Fechar').click();
    });
    await step('corrige caderno (vê foto)', async () => {
      await page.locator('li', { hasText: 'Exercício no caderno' }).getByTitle('Entregas').click();
      await page.getByText('Caio Teste').first().waitFor({ timeout: 8000 });
      const card = page.locator('div.bg-white.rounded-2xl', { hasText: 'Caio Teste' }).first();
      await card.getByText('caderno.png').waitFor();
      await card.getByRole('button', { name: /Corrigir|Atualizar/ }).click();
      await page.getByText('Nota salva.').waitFor({ timeout: 8000 });
      await page.getByLabel('Fechar').click();
    });
    await step('detalhe do aluno', async () => {
      await page.goto(`${BASE}/teacher/students`);
      await page.getByText('Caio Teste').click();
      await page.getByText('Entregas nas suas atividades').waitFor({ timeout: 8000 });
      await page.waitForLoadState('networkidle');
      await shot('student-detail');
    });
    await step('analytics', async () => {
      await page.goto(`${BASE}/teacher/analytics`);
      await page.waitForLoadState('networkidle');
      await shot('analytics');
    });
    await finish();
  }
  {
    const { page, step, shot, finish, BASE } = await start('04s');
    await step('login aluno', () => login(page, creds.student3, creds.pwd));
    await step('aluno vê nota e comentário', async () => {
      await page.goto(`${BASE}/student/grades`);
      await page.getByText('18/20').first().waitFor({ timeout: 8000 });
      await shot('grades');
      await page.getByText('Present Perfect Exercise').first().click();
      await page.getByText('Muito bom!', { exact: false }).waitFor({ timeout: 8000 });
      await shot('feedback');
    });
    await step('perfil real', async () => {
      await page.goto(`${BASE}/student/profile`);
      await page.getByText('Conquistas').waitFor({ timeout: 8000 });
      await shot('profile');
    });
    await finish();
  }
  for (const who of ['teacher', 'student3']) {
    const { page, step, shot, finish, BASE } = await start(`04m-${who}`, { mobile: true });
    await step(`mobile login ${who}`, () => login(page, creds[who], creds.pwd));
    const paths = who === 'teacher'
      ? ['teacher/dashboard', 'teacher/activities', 'teacher/assignments', 'teacher/students']
      : ['student/dashboard', 'student/activities', 'student/assignment', 'student/progress'];
    for (const p of paths) {
      await step(`mobile ${p}`, async () => {
        await page.goto(`${BASE}/${p}`);
        await page.waitForLoadState('networkidle');
        const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
        await shot(p.replace('/', '-'));
        if (overflow > 2) throw new Error(`rolagem horizontal de ${overflow}px`);
      });
    }
    await finish();
  }
})();
