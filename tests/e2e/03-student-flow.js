const { start, login } = require('./lib');
const creds = require('./creds.json');
const path = require('path');
const fs = require('fs');

(async () => {
  const { page, step, shot, finish, BASE } = await start('03');
  const photo = path.join(__dirname, 'caderno.png');
  // PNG 1x1 válido
  fs.writeFileSync(photo, Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==', 'base64'));

  await step('login aluno', () => login(page, creds[process.env.WHO || 'student'], creds.pwd));
  await step('dashboard do aluno', async () => {
    await page.getByText(new RegExp('Olá, ' + (process.env.NAME || 'Ana'))).waitFor({ timeout: 8000 });
    await page.waitForLoadState('networkidle');
    await shot('dashboard');
  });

  await step('lista de tarefas', async () => {
    await page.goto(`${BASE}/student/assignment`);
    await page.getByText('Present Perfect - Semana 1').waitFor({ timeout: 8000 });
    await shot('assignments');
  });

  await step('abre plano, responde questão e conclui', async () => {
    await page.getByText('Present Perfect - Semana 1').click();
    await page.getByPlaceholder('Sua resposta').waitFor({ timeout: 8000 });
    await page.getByPlaceholder('Sua resposta').fill('went');
    await page.getByRole('button', { name: 'Responder' }).click();
    await page.getByText('Ainda não.').waitFor({ timeout: 8000 });
    await page.getByPlaceholder('Sua resposta').fill('Gone');
    await page.getByRole('button', { name: 'Responder' }).click();
    await page.getByText('Correto!').waitFor({ timeout: 8000 });
    await page.getByText('100%').first().waitFor({ timeout: 8000 });
    await shot('opened-assignment');
  });

  await step('aluno baixa anexo do conteúdo', async () => {
    const popup = page.waitForEvent('popup', { timeout: 8000 }).catch(() => null);
    await page.getByRole('button', { name: 'material.pdf' }).first().click();
    const p = await popup;
    if (!p) throw new Error('anexo não abriu');
    await p.close();
  });

  await step('desmarca e marca conteúdo', async () => {
    await page.getByRole('button', { name: /Concluído/ }).click();
    await page.getByRole('button', { name: /Marcar como concluído/ }).waitFor({ timeout: 8000 });
    await page.getByRole('button', { name: /Marcar como concluído/ }).click();
    await page.getByRole('button', { name: /Concluído/ }).waitFor({ timeout: 8000 });
  });

  await step('atividades: revisão da semana', async () => {
    await page.goto(`${BASE}/student/activities`);
    await page.getByText('Quiz semanal: Present Perfect').waitFor({ timeout: 8000 });
    await shot('activities-weekly');
  });

  await step('responde quiz semanal', async () => {
    await page.getByText('Quiz semanal: Present Perfect').click();
    await page.getByText('has finished', { exact: true }).click();
    await page.getByRole('button', { name: 'Falso' }).click();
    await page.getByPlaceholder('Sua resposta').fill('eaten');
    await page.getByRole('button', { name: /Enviar respostas/ }).click();
    await page.getByText('10/10 pts').first().waitFor({ timeout: 8000 });
    await shot('quiz-result');
  });

  await step('aba Gramática e pasta', async () => {
    await page.goto(`${BASE}/student/activities`);
    await page.getByRole('tab', { name: 'Gramática' }).click();
    await page.getByRole('button', { name: /Present Perfect/ }).first().click();
    await page.getByRole('heading', { name: 'Present Perfect' }).waitFor({ timeout: 8000 });
    await page.waitForLoadState('networkidle');
    await shot('topic');
  });

  await step('explicação: concluir', async () => {
    await page.getByText('O que é o Present Perfect').click();
    await page.getByRole('button', { name: /Li e entendi/ }).click();
    await page.getByText('Corrigida').waitFor({ timeout: 8000 });
    await page.goBack();
  });

  await step('vídeo: link abre e concluir', async () => {
    await page.getByText('Vídeo curto: Present Perfect').click();
    await page.getByRole('link', { name: /Abrir o vídeo/ }).waitFor({ timeout: 8000 });
    await page.getByRole('button', { name: /Assisti ao vídeo/ }).click();
    await page.getByText('Corrigida').waitFor({ timeout: 8000 });
    await page.goBack();
  });

  await step('wordwall: link do jogo', async () => {
    await page.getByText('Jogo: Present Perfect').click();
    const href = await page.getByRole('link', { name: /Abrir o jogo no Wordwall/ }).getAttribute('href');
    if (!href.startsWith('https://wordwall.net/')) throw new Error(href);
    await page.getByRole('button', { name: /Concluí o jogo/ }).click();
    await page.getByText('Corrigida').waitFor({ timeout: 8000 });
    await page.goBack();
  });

  await step('exercício de escrita', async () => {
    await page.getByText('Present Perfect Exercise').click();
    await page.getByPlaceholder('Escreva sua resposta aqui...').fill('I have visited Paris. She has never eaten sushi.');
    await page.getByRole('button', { name: /Enviar para correção/ }).click();
    await page.getByText(/aguardando correção/).first().waitFor({ timeout: 8000 });
    await shot('writing');
    await page.goBack();
  });

  await step('exercício no caderno com foto', async () => {
    await page.getByRole('button').filter({ hasText: 'Exercício no caderno' }).first().click();
    await page.locator('input[type="file"]').setInputFiles(photo);
    await page.getByText('caderno.png').waitFor();
    await page.getByRole('button', { name: /Enviar para correção/ }).click();
    await page.getByText(/aguardando correção/).first().waitFor({ timeout: 8000 });
    await shot('notebook');
    await page.goBack();
  });

  await step('teste de conhecimento (1 tentativa)', async () => {
    await page.getByRole('button').filter({ hasText: 'Teste de conhecimento' }).first().click();
    page.on('dialog', (d) => d.accept());
    await page.getByText('have', { exact: true }).click();
    await page.getByRole('button', { name: 'Verdadeiro' }).click();
    await page.getByRole('button', { name: /Enviar respostas/ }).click();
    await page.getByText('10/10 pts').first().waitFor({ timeout: 8000 });
    if (await page.getByRole('button', { name: /Enviar respostas/ }).count()) throw new Error('permitiu refazer o teste');
    await page.goBack();
  });

  await step('pasta mostra status', async () => {
    await page.reload();
    await page.waitForLoadState('networkidle');
    await shot('topic-after');
  });

  for (const p of ['progress', 'grades', 'profile', 'dashboard']) {
    await step(`aluno abre ${p}`, async () => {
      await page.goto(`${BASE}/student/${p}`);
      await page.waitForLoadState('networkidle');
      await shot(`page-${p}`);
    });
  }
  await finish();
})();
