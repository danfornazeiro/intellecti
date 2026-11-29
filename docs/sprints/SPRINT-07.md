# Sprint 07 — Revisão semanal e pontos

**Período planejado:** 22/02 – 05/03/2027 · **Branch:** `sprint/07-revisao-semanal-pontos`

## O que foi feito
"Recursos para estudos semanais: atividades práticas de revisão valendo pontos e com datas específicas":
- Qualquer atividade pode ser marcada como **revisão semanal** (exige início e prazo — regra da sprint 05).
- O aluno vê as revisões da semana (segunda a domingo) com pontos possíveis, ganhos e pendências, e pode
  navegar entre semanas.
- **Pontuação do aluno** = pontos das atividades corrigidas + notas das atribuições de planos de estudo.
- **Ranking**: completo para o professor; top 10 para os alunos (sem sobrenome).

## Endpoints
| Quem | Rota | Retorno |
|---|---|---|
| Aluno | `GET /api/student/activities/weekly?date=AAAA-MM-DD` | `WeeklyReviewDTO` |
| Aluno | `GET /api/student/activities/points` | `PointsDTO` do aluno logado |
| Aluno | `GET /api/student/activities/ranking` | top 10 |
| Professor | `GET /api/teacher/activities/weekly?date=` | revisões da semana + nº de entregas |
| Professor | `GET /api/teacher/activities/ranking` | ranking completo |

## Como funciona
- Semana: `WeeklyReviewService.weekOf(data)` → segunda-feira (`TemporalAdjusters.previousOrSame(MONDAY)`) até domingo.
- Uma atividade entra na semana quando o período dela **cruza** a semana:
  ```java
  where a.weeklyReview = true and a.availableAt <= :weekEnd and a.dueDate >= :weekStart   // ActivityRepository
  ```
- `PointsService.ranking()` soma tudo com duas consultas agregadas (sem carregar entregas uma a uma):
  `ActivitySubmissionRepository.sumPointsByStudent()` (total, só revisão semanal, nº corrigidas) e
  `AssignmentStudentRepository.sumGradesByStudent()`. Empates recebem a mesma posição.

## Observação
As atribuições de planos de estudo são removidas pelo fechamento diário depois do prazo (regra do
documento original); com isso, as notas delas deixam de contar nos pontos. Se quiserem manter o histórico,
basta trocar a exclusão por status `CLOSED` em `AssignmentService.closeExpiredAssignments`.

## Testes
`tests/api/smoke_s7.py`: semana começando na segunda, pontos (atividades + atribuição), ranking ordenado,
semana antiga vazia, acesso negado ao ranking do professor.
