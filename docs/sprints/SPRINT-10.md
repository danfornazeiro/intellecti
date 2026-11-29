# Sprint 10 — Qualidade, desempenho e conteúdo de exemplo

**Período planejado:** 05/04 – 16/04/2027 · **Branch:** `sprint/10-qualidade`

## O que foi feito
- **Skeletons** nas telas antigas (tarefas, plano aberto, alunos, perfil, atribuições, planos de estudo) no lugar
  de spinners — e a tela de planos, que mostrava "0 planos" até a resposta chegar, ganhou estado de carregamento.
- **Carregamento sob demanda**: cada tela vira um chunk separado (`React.lazy` + `Suspense` em `App.tsx`);
  o bundle inicial caiu de > 500 kB para ~420 kB. Há `Suspense` dentro dos layouts, então o menu lateral continua
  visível enquanto a página carrega.
- `tsc` sem erros no código da aplicação (imports e variáveis sem uso removidos).
- **Conteúdo de exemplo**: `POST /api/teacher/activities/examples` + botão "Criar pastas de exemplo".
- README com instruções, variáveis de ambiente e testes; proxy do Vite configurável (`VITE_PROXY_TARGET`).
- Testes de API versionados em `tests/api/`.

## Conteúdo de exemplo — `service/activities/ExampleContentService.java`
- **Present Perfect** (Gramática, Teens): explicação, vídeo curto, *Present Perfect Exercise* (escrita),
  jogo do Wordwall, exercício no caderno, **quiz semanal** (3 questões, vale para a semana atual) e teste de conhecimento.
- **Wild Animals** (Vocabulário, Kids): explicação, *Wild animals – wordsearch (kids)* no Wordwall e quiz.
- É idempotente (não duplica se a pasta já existe) e usa os próprios serviços (`ActivityLibraryService`,
  `ActivityQuestionService`), então passa pelas mesmas validações.
- Os links apontam para **buscas reais** no YouTube e na comunidade do Wordwall; o professor troca pelo
  material dele.

## Como rodar os testes
```bash
cd backend && ./mvnw test                                                  # 36 testes unitários
python tests/api/smoke.py http://localhost:8080/api s2 s3 s4 s5 s6 s7 s10   # API (use um banco de teste)
```
