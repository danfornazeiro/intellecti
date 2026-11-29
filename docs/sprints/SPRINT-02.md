# Sprint 02 — Planos de estudo completos e questões de fixação

**Período planejado:** 14/12 – 25/12/2026 · **Branch:** `sprint/02-planos-de-estudo`

## O que foi feito
- Edição do plano (título, descrição, status rascunho/publicado).
- Edição e remoção de dias e de conteúdos.
- Questão de fixação por conteúdo: **pergunta**, resposta correta, explicação e pontuação
  (a tabela `question` não tinha o enunciado — adicionado na migração `V12__ADD_QUESTION_STATEMENT.sql`).
- O aluno recebe a pergunta **sem** gabarito; o professor vê tudo.
- Front: os botões **View** e **Edit** dos cards de plano (que não faziam nada) abrem o novo editor;
  removida a barra de progresso fictícia (fixa em 45%).

## Endpoints novos (`LessonsController`, somente professor dono)
| Método | Rota | Função |
|---|---|---|
| PUT | `/api/lessons/study-plan/{id}` | Edita plano |
| PUT / DELETE | `/api/lessons/day/{dayId}` | Edita / remove dia |
| PUT / DELETE | `/api/lessons/content/{contentId}` | Edita / remove conteúdo |
| PUT / DELETE | `/api/lessons/content/{contentId}/question` | Cria-ou-substitui / remove a questão |

## Como funciona
- **Uma questão por conteúdo** (`question.content_id` é `UNIQUE`). `LessonsService.saveQuestion` reaproveita a
  existente ou cria uma nova (`content.setQuestion(question)`), por isso o endpoint é `PUT` (idempotente).
- **Visões diferentes no mesmo mapper** — `dto/lessons/mapper/StudyPlanMapper.java`:
  ```java
  public StudyPlanResponseDTO toDTO(StudyPlans p)        { return toDTO(p, true);  } // professor
  public StudyPlanResponseDTO toStudentDTO(StudyPlans p) { return toDTO(p, false); } // aluno
  ```
  Com `includeAnswers = false`, `correctAnswer` e `explanation` saem nulos. `OpenedAssignmentMapper` usa
  `toStudentDTO`, eliminando o código duplicado que existia.
- Remover dia/conteúdo usa `orphanRemoval` do JPA + `ON DELETE CASCADE` do banco (sprint 01).

## Front-end
- `frontend/src/components/teacher/StudyPlanEditor.tsx`: modal com dados básicos, publicar/voltar para
  rascunho, CRUD de dias (`DayEditor`), conteúdos (`ContentEditor`) e questão de fixação.
- `frontend/src/services/lessonService.ts`: `updateStudyPlan`, `updateDay`, `deleteDay`, `updateContent`,
  `deleteContent`, `saveQuestion`, `deleteQuestion`, `publishStudyPlan`, `fetchStudyPlanById`.

## Testes
`tests/api/smoke_s2.py`: edição, dono (403), questão com/sem enunciado, aluno sem gabarito, remoções.
