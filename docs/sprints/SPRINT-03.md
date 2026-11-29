# Sprint 03 — Progresso individual do aluno

**Período planejado:** 28/12/2026 – 08/01/2027 · **Branch:** `sprint/03-progresso-aluno`

## Problema encontrado
O cálculo de percentual estava comentado em `OpenAssignmentAndStudyPlan` e usava `days.is_completed`,
uma coluna **global**: se um aluno concluísse o dia, ele ficaria concluído para todos. O percentual da
atribuição nunca saía de 0%.

## O que foi feito
- Progresso por **aluno + atribuição + conteúdo** na tabela `student_progress` (já existia, sem uso).
- Percentual recalculado a cada conteúdo concluído/desmarcado; em 100% a atribuição fica `completed`.
- O aluno responde a questão de fixação e recebe acerto, gabarito, explicação e pontos.
- Nota da atribuição = soma dos pontos das questões acertadas.
- O professor acompanha o progresso e a nota de cada aluno.
- Migração `V13__STUDENT_PROGRESS_ANSWERS.sql`: colunas `answer`, `correct`, `points_earned`.

## Endpoints
| Quem | Método | Rota |
|---|---|---|
| Aluno | GET | `/api/student-assignment/{id}/progress` |
| Aluno | POST / DELETE | `/api/student-assignment/{id}/contents/{contentId}/complete` |
| Aluno | POST | `/api/student-assignment/{id}/contents/{contentId}/answer` `{ "answer": "..." }` |
| Professor | GET | `/api/assignment/{assignmentId}/progress` |

`GET /api/assignment/open/{id}` passou a devolver também `progress`, `availableAt` e `dueDate`.

## Como funciona — `service/StudentProgressService.java`
- `setContentCompleted(...)` / `answerQuestion(...)` primeiro chamam
  `assignmentService.findOwnedStudentAssignment` (dono + data de início) e conferem que o conteúdo pertence
  ao plano daquela atribuição (`findContentOfAssignment`).
- `recalculate(...)`:
  ```java
  double percentage = calculatePercentage(done, contents.size()); // 1 casa decimal
  assignmentStudent.setGrade((double) points);
  assignmentStudent.setCompleted(!contents.isEmpty() && done == contents.size());
  ```
- **Correção tolerante** (`util/AnswerMatcher` a partir da sprint 06): ignora maiúsculas, acentos,
  espaços extras e pontuação final — `" Gone. "` == `"gone"`. Um bug real foi pego pelo teste de API:
  o `trim` acontecia depois de remover a pontuação; corrigido e coberto por `StudentProgressServiceTest`.

## Front-end
- `components/student/ContentCard.tsx`: botão "Marcar como concluído", caixa de resposta com feedback
  (correto / resposta esperada / explicação) e anexos.
- `components/student/OpenedAssignmentScreen.tsx`: barra de progresso, pontos, prazo e ✓ nos dias concluídos.
- `components/teacher/Assignments.tsx`: "Ver progresso" mostra barra e pontos por aluno; status
  (ativa/agendada) calculado pelas datas.

## Testes
`StudentProgressServiceTest` (correção e percentual) e `tests/api/smoke_s3.py`.
