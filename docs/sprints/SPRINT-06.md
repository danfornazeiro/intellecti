# Sprint 06 — Quiz, teste de conhecimento, entregas e correção

**Período planejado:** 08/02 – 19/02/2027 · **Branch:** `sprint/06-quiz-e-entregas`

## O que foi feito
- Questões de quiz/teste (`ActivityQuestion`): **múltipla escolha**, **verdadeiro/falso** e **resposta curta**,
  com pontos e explicação.
- Entregas dos alunos (`ActivitySubmission`, uma por aluno e atividade) com respostas (`SubmissionAnswer`)
  e arquivos (`stored_file.submission_id`).
- Migração `V16__ACTIVITY_QUESTIONS_AND_SUBMISSIONS.sql`.

## Regras por tipo — `service/activities/SubmissionService.java`
| Tipo | Como o aluno entrega | Correção |
|---|---|---|
| Explicação, Vídeo, Wordwall | botão de concluir | automática, pontuação integral |
| Exercício online (escrita) | texto obrigatório | professor (nota + comentário) |
| Exercício no caderno | foto/arquivo obrigatório (+ comentário opcional) | professor |
| Quiz | respostas das questões | automática; **pode refazer** |
| Teste de conhecimento | respostas das questões | automática; **uma tentativa** |

- Entregas só são aceitas entre a data de início e o prazo (`checkWindow`).
- Depois que o professor corrige um exercício, o aluno não pode reenviar.
- A nota máxima vem de `Activity.maxScore()`: soma das questões (quiz/teste) ou pontos da atividade.

## Endpoints
**Aluno:** `GET/POST /api/student/activities/{id}/submission` (POST multipart: `answerText`, `files`),
`POST /api/student/activities/{id}/quiz` `{ "answers": [{ "questionId", "answer" }] }`.
`GET /submission` devolve **204** quando ainda não há entrega.

**Professor:** `POST /api/teacher/activities/{id}/questions`, `PUT/DELETE /questions/{qid}`,
`GET /{id}/submissions`, `PUT /submissions/{sid}/grade` `{ "score", "feedback" }`.

## Como funciona
- `ActivityQuestionService.apply` valida: múltipla escolha precisa de ≥ 2 alternativas e a resposta deve ser
  uma delas; em V/F aceita `true/false/verdadeiro/falso/v/f` e grava `"true"`/`"false"`.
- Correção: `ActivityQuestionService.isCorrect` usa `util/AnswerMatcher` (o mesmo critério tolerante da sprint 03).
- O aluno recebe as questões **sem** gabarito (`ActivityMapper.toStudentDTO`); o gabarito e a explicação só
  aparecem no resultado (`SubmissionDTO.answers`) depois de corrigido.
- Fotos da entrega: visíveis só para o aluno que enviou e para o professor da atividade
  (`FileAccessService.canReadSubmission`).
- A pasta do aluno já traz o status de cada atividade (`mySubmission`) em uma consulta
  (`findByStudentUserUsernameAndActivityIdIn`).

## Testes
`tests/api/smoke_s6.py`: validação de questões, correção automática (7/10 → refaz → 10/10), teste com 1 tentativa,
escrita sem texto (400), caderno sem foto (400), foto visível ao professor e bloqueada a outro aluno,
nota acima do máximo (400), reenvio após correção (400).
