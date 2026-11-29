const { start, login } = require('./lib');
const creds = require('./creds.json');
const path = require('path');
const fs = require('fs');

(async () => {
  const { page, step, shot, finish, BASE } = await start('02');
  const pdf = path.join(__dirname, 'material.pdf');
  fs.writeFileSync(pdf, '%PDF-1.4\n% Present Perfect resumo\n');

  await step('login professor', () => login(page, creds.teacher, creds.pwd));

  await step('cria plano pelo assistente', async () => {
    await page.goto(`${BASE}/teacher/create-plan`);
    await page.fill('input[placeholder^="e.g., Business English"]', 'Present Perfect - Semana 1');
    await page.fill('textarea[placeholder^="Describe what students"]', 'Plano introdutório');
    await page.getByRole('button', { name: /Next: Add Days/ }).click();
    await page.fill('input[placeholder="Day title"]', 'Dia 1 - Estrutura');
    await page.getByRole('button', { name: /Next: Add Content/ }).click();
    await page.getByRole('button', { name: /^Lesson$/ }).first().click();
    await shot('wizard-step3');
    await page.getByRole('button', { name: /Publish Plan/ }).click();
    await page.getByText('Present Perfect - Semana 1').first().waitFor({ timeout: 10000 });
    await shot('plans-after-create');
  });

  await step('abre editor e publica plano', async () => {
    await page.getByRole('button', { name: /Edit/ }).first().click();
    await page.getByText('Editar plano').waitFor();
    await page.getByRole('button', { name: /^Publicar$/ }).click();
    await page.getByText('Plano publicado!').waitFor({ timeout: 8000 });
  });

  await step('adiciona questão de fixação ao conteúdo', async () => {
    await page.getByRole('button', { name: /Adicionar questão/ }).first().click();
    await page.fill('input[placeholder="Pergunta"]', 'Particípio de go?');
    await page.fill('input[placeholder="Resposta correta"]', 'gone');
    await page.getByRole('button', { name: /Salvar questão/ }).click();
    await page.getByText('Questão salva.').waitFor({ timeout: 8000 });
  });

  await step('anexa PDF ao conteúdo', async () => {
    await page.locator('input[type="file"]').first().setInputFiles(pdf);
    await page.getByText(/material.pdf/).first().waitFor({ timeout: 8000 });
    await shot('editor-with-attachment');
    await page.getByLabel('Fechar').first().click();
  });

  await step('cria atribuição para os alunos', async () => {
    await page.goto(`${BASE}/teacher/assignments`);
    await page.getByRole('button', { name: /New Assignment/ }).click();
    await page.locator('select').first().selectOption({ label: 'Present Perfect - Semana 1' });
    await page.getByRole('button', { name: /Ana Souza/ }).first().click();
    await page.getByRole('button', { name: /Bia Lima/ }).first().click();
    const due = new Date(Date.now() + 5 * 86400000).toISOString().slice(0, 10);
    await page.locator('input[type="date"]').nth(1).fill(due);
    await page.getByRole('button', { name: /Publish Assignment/ }).click();
    await page.getByText(/publicado com sucesso/).waitFor({ timeout: 8000 });
    await page.waitForTimeout(800);
    await shot('assignments');
  });

  await step('cria pastas de exemplo', async () => {
    await page.goto(`${BASE}/teacher/activities`);
    await page.getByRole('button', { name: /Criar pastas de exemplo/ }).click();
    await page.getByText('Present Perfect', { exact: true }).first().waitFor({ timeout: 10000 });
    await shot('activities-grammar');
  });

  await step('abre pasta e cria atividade com anexo', async () => {
    await page.getByRole('button', { name: 'Abrir pasta' }).first().click();
    await page.getByRole('heading', { name: 'Present Perfect' }).waitFor();
    await shot('topic-view');
    await page.getByRole('button', { name: /Adicionar/ }).first().click();
    await page.fill('input[placeholder="Ex.: Present Perfect Exercise"]', 'Resumo em PDF');
    await page.getByText('Publicada (visível aos alunos)').click();
    await page.getByRole('button', { name: /^Salvar$/ }).click();
    await page.getByText(/Atividade criada/).waitFor({ timeout: 8000 });
    await page.locator('input[type="file"]').first().setInputFiles(pdf);
    await page.getByText(/material.pdf/).first().waitFor({ timeout: 8000 });
    await shot('activity-editor');
    await page.getByRole('button', { name: 'Fechar' }).last().click();
  });

  await step('abre quiz e vê questões', async () => {
    await page.locator('li', { hasText: 'Quiz semanal: Present Perfect' }).getByTitle('Editar').click();
    await page.getByText('Questões (3)').waitFor({ timeout: 8000 });
    await shot('quiz-editor');
    await page.getByRole('button', { name: 'Fechar' }).last().click();
  });

  await step('revisão semanal do professor', async () => {
    await page.goto(`${BASE}/teacher/activities`);
    await page.getByRole('tab', { name: /Revisão semanal/ }).click();
    await page.getByText('Quiz semanal: Present Perfect').waitFor({ timeout: 8000 });
    await shot('weekly');
  });

  for (const p of ['dashboard', 'analytics']) {
    await step(`painel ${p} com dados reais`, async () => {
      await page.goto(`${BASE}/teacher/${p}`);
      await page.waitForLoadState('networkidle');
      await shot(p);
    });
  }
  await finish();
})();
