# Planejamento de Sprints — Intellecti

Prazo de entrega: **5 meses** (30/11/2026 → 30/04/2027).
Cadência: **11 sprints de 2 semanas** (10 de desenvolvimento + 1 de homologação/entrega).
Cada sprint é entregue em uma branch própria `sprint/NN-<tema>`, criada a partir da sprint anterior,
e integrada em `develop` → `main` via Pull Request ao final da sprint.

| Sprint | Período | Branch | Objetivo |
|---|---|---|---|
| 01 | 30/11 – 11/12/2026 | `sprint/01-seguranca-base` | Correções de segurança, autorização por perfil, isolamento de dados, erros padronizados, CORS, agendador |
| 02 | 14/12 – 25/12/2026 | `sprint/02-planos-de-estudo` | Edição/remoção de dias e conteúdos, questões de fixação, ordenação, publicação pelo front |
| 03 | 28/12/2026 – 08/01/2027 | `sprint/03-progresso-aluno` | Progresso individual por conteúdo, percentual da atribuição, resposta das questões de fixação |
| 04 | 11/01 – 22/01/2027 | `sprint/04-arquivos` | Upload/download de arquivos (anexos) com controle de acesso |
| 05 | 25/01 – 05/02/2027 | `sprint/05-biblioteca-atividades` | Abas (Gramática, Vocabulário, Skills), pastas por tema e atividades por tipo (back-end) |
| 06 | 08/02 – 19/02/2027 | `sprint/06-quiz-e-entregas` | Quiz, teste de conhecimento, entregas dos alunos, correção automática e manual |
| 07 | 22/02 – 05/03/2027 | `sprint/07-revisao-semanal-pontos` | Atividades de revisão semanal com datas e pontos, placar de pontos |
| 08 | 08/03 – 19/03/2027 | `sprint/08-front-professor-atividades` | Telas do professor: abas, pastas, criação de atividades, anexos, correção |
| 09 | 22/03 – 02/04/2027 | `sprint/09-front-aluno-atividades` | Telas do aluno: abas, pastas, vídeo, Wordwall, exercícios, quiz, entregas, semana, pontos |
| 10 | 05/04 – 16/04/2027 | `sprint/10-qualidade` | Testes automatizados, conteúdo de exemplo (Present Perfect, Wild Animals), documentação da API |
| 11 | 19/04 – 30/04/2027 | `sprint/11-entrega` | Homologação, ajustes finais, guia de deploy e release notes |

## Escopo funcional (resumo)

### Contas e acesso
- Cadastro de aluno e professor com perfis separados; e-mail e usuário únicos.
- Login com JWT, sessão stateless, senha com BCrypt (mín. 8 caracteres + 1 caractere especial).
- Autorização por perfil (`ROLE_TEACHER`/`ROLE_STUDENT`) e verificação de dono em cada recurso.
- CORS configurável por variável de ambiente; Swagger em `/swagger-ui.html`.

### Planos de estudo e atribuições
- Plano → dias → conteúdos ordenados; rascunho/publicado; questões de fixação por conteúdo.
- Atribuição a vários alunos com início e prazo; progresso individual; fechamento diário automático.

### Atividades na plataforma
- Abas: **Gramática**, **Vocabulário**, **Skills**.
- Pastas por tema (ex.: *Present Perfect*, *Wild Animals – kids*), cada uma com:
  explicação, vídeo curto, exercício online de escrita, jogo do Wordwall (link), exercício para o caderno,
  quiz e teste de conhecimento.
- Anexos de arquivos nas atividades e nas entregas dos alunos.
- Revisão semanal: atividades práticas valendo pontos, com data de início e prazo.

### Engajamento
- Streak diário atualizado no login e histórico de dias acessados.
