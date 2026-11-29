# Sprint 09 — Telas do aluno: atividades, entregas, revisão semanal e pontos

**Período planejado:** 22/03 – 02/04/2027 · **Branch:** `sprint/09-front-aluno-atividades`

## O que foi feito
Novo item **Atividades** no menu do aluno:
- Painel de pontos (total, posição, pontos de revisão semanal, dias seguidos) e ranking da turma.
- Abas **Desta semana** (revisão semanal), **Gramática**, **Vocabulário** e **Skills**.
- Pasta com seções por tipo e status de cada atividade: pontos ganhos, aguardando correção, bloqueada
  (ainda não começou) ou prazo encerrado; barra "x de y atividades feitas".
- "Player" de cada tipo de atividade:
  - **Explicação** → texto + anexos + "Li e entendi".
  - **Vídeo** → iframe do YouTube/Vimeo (ou botão para abrir o link) + "Assisti ao vídeo".
  - **Wordwall** → iframe quando o link é de embed, senão botão "Abrir o jogo no Wordwall" + "Concluí o jogo".
  - **Exercício online** → caixa de texto + "Enviar para correção".
  - **Exercício no caderno** → "Tirar foto ou escolher arquivo" (abre a câmera no celular, `capture="environment"`).
  - **Quiz / Teste** → alternativas, V/F ou resposta curta; o teste avisa que só há uma tentativa.
- Resultado: nota, comentário do professor e, por questão, resposta dada, correta e explicação.

## Rotas
`/student/activities`, `/student/activities/topic/:topicId`, `/student/activities/item/:activityId`.

## Como funciona (arquivos em `frontend/src/components/student/activities/`)
| Arquivo | Responsabilidade |
|---|---|
| `StudentActivitiesPage.tsx` | abas, `PointsBar` (pontos + ranking sob demanda) |
| `WeeklyReview.tsx` | semana com barra de pontos ganhos e lista |
| `StudentTopicView.tsx` | seções por tipo |
| `ActivityRow.tsx` | linha com o status vindo de `mySubmission` |
| `StudentActivityView.tsx` | `Material`, `CompleteButton`, `ExerciseForm`, `QuizForm`, `SubmissionResult` |

A tela decide o formulário pelo tipo e pelas regras do back-end (bloqueada, prazo, teste já feito, exercício já
corrigido), carregando atividade e entrega em paralelo (`Promise.all`). Todas as telas usam skeletons.
