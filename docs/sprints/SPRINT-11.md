# Sprint 11 — Homologação no navegador e entrega

**Período planejado:** 19/04 – 30/04/2027 · **Branch:** `sprint/11-entrega`

## Como foi testado
Backend e frontend rodando localmente (API em `:8080` com PostgreSQL limpo, Vite em `:5173`) e testes manuais
automatizados no **Google Chrome** com Playwright (`tests/e2e/`), em desktop (1366×860) e celular (390×844).
Cada cenário registra erros de console, respostas HTTP ≥ 400 da API, tempo de cada tela e screenshot.

| Cenário | Cobertura |
|---|---|
| `01-auth-teacher.js` | cadastro (senha fraca rejeitada), login errado com mensagem, todas as telas do professor |
| `02-teacher-flow.js` | criar plano no assistente, publicar, questão de fixação, anexo, atribuir a 2 alunos, pastas de exemplo, atividade com anexo, quiz, revisão semanal, dashboard e analytics |
| `03-student-flow.js` | dashboard, tarefas, responder questão (errada e certa), anexo, concluir/desmarcar, quiz semanal, explicação, vídeo, Wordwall, escrita, caderno com foto, teste (1 tentativa), progresso, notas, perfil |
| `04-grading-mobile.js` | professor corrige escrita e caderno, detalhe do aluno; aluno vê nota e comentário; 8 telas no celular sem rolagem horizontal |

Resultado final: todos os cenários passando, **nenhum erro de console ou de API**, telas abrindo em ~1 s.

## Problemas encontrados e corrigidos
1. **Nenhuma mensagem aparecia no app** — o `<Toaster />` do `sonner` nunca foi montado. Corrigido em
   `frontend/src/main.tsx`.
2. **Página montada duas vezes / texto digitado apagado** — os layouts usavam `AnimatePresence mode="wait"` com
   `key={pathname}` em volta do `<Outlet />`. Durante a animação de saída o container antigo já renderizava a
   nova página e depois um segundo container a montava de novo: o que o aluno digitava nos primeiros ~200 ms
   sumia e cada tela fazia as requisições duas vezes. Agora há apenas animação de entrada
   (`StudentLayout.tsx`, `TeacherLayout.tsx`) — a navegação ficou ~200 ms mais rápida.
3. **Dashboard e Analytics do professor eram fictícios** (gráficos e números fixos, "Alex Johnson").
   Novo `GET /api/teacher/overview` (`TeacherOverviewService`): alunos, planos, atribuições, entregas por semana
   (8 semanas), conclusão média, nota média, engajamento da semana, atividades mais difíceis, entregas recentes e
   top 5 do ranking. `TeacherDashboard.tsx` e `Analytics.tsx` reescritos sobre esses dados.
4. **Tela de alunos fictícia** ("0 lessons", nota "A", histórico inventado). Lista com pontos, posição e último
   acesso; detalhe com `GET /api/teacher/overview/students/{id}` (atribuições e entregas **somente** do professor logado).
5. **Dashboard, Progresso/Notas e Perfil do aluno fictícios** ("Hey, Alex!", "2,840 pontos", "B1 Level").
   Agora usam `/me/student`, atribuições, revisão semanal, pontos e o novo `GET /api/student/activities/submissions`;
   conquistas calculadas a partir dos dados reais; removidos controles sem função (bio editável, troca de senha).
6. Menu do aluno destacava "Progress" e "Grades" juntos; "1 dias" → "1 dia"; mês do calendário capitalizado.

## Como executar a homologação
```bash
# banco limpo + API em :8080 + front em :5173 (ver README)
cd tests/e2e && npm install && npm test
```
As capturas de tela ficam em `tests/e2e/shots/` (ignoradas pelo git).

## Entrega
- Integração sugerida: PR de cada `sprint/NN` em ordem para `develop` e, ao final, `develop` → `main`.
- Variáveis de produção: `DATABASE_URL`, `DATABASE_NAME`, `DATABASE_PASSWORD`, `JWT_SECRET`,
  `CORS_ALLOWED_ORIGINS` (URL do front) e, no front, `VITE_API_BASE_URL`.
- Documentação de todas as sprints: `docs/sprints/`.
