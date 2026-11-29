# Sprint 08 — Telas do professor: biblioteca de atividades

**Período planejado:** 08/03 – 19/03/2027 · **Branch:** `sprint/08-front-professor-atividades`

## O que foi feito
Novo item **Atividades** no menu do professor (`/teacher/activities`):
- Abas **Gramática**, **Vocabulário**, **Skills** e **Revisão semanal**.
- Grade de pastas com público-alvo e contagem por tipo de atividade; criar, editar e excluir pasta.
- Pasta (`/teacher/activities/:topicId`) organizada em **seções por tipo**: explicação, vídeo curto, exercício
  online, Wordwall, exercício no caderno, quiz e teste — cada uma com "Adicionar".
- Editor de atividade: textos, link (com prévia do vídeo), pontos, datas, revisão semanal, publicar/rascunho,
  **anexos** e **editor de questões** (múltipla escolha com seleção da correta, V/F, resposta curta).
- **Entregas**: lista por atividade com texto, fotos/arquivos e respostas do quiz; correção com nota e comentário.
- Revisão semanal navegável por semana, com nº de entregas, e ranking de pontos.

## Como funciona (arquivos em `frontend/src/components/teacher/activities/`)
| Arquivo | Responsabilidade |
|---|---|
| `ActivitiesPage.tsx` | abas, grade de pastas, `TopicFormModal`, `RankingCard` |
| `TopicView.tsx` | seções por tipo, publicar/despublicar, excluir, abre editor e entregas; aceita `?activity=id` para abrir direto |
| `ActivityEditorModal.tsx` | formulário por tipo (`CONTENT_LABEL`), anexos e `QuestionsEditor`/`QuestionForm` |
| `SubmissionsModal.tsx` | `SubmissionCard` com correção manual (escrita/caderno) |
| `WeeklyPanel.tsx` | semana atual ± navegação |

Serviços e tipos ficam em `frontend/src/services/activityService.ts` (`teacherActivities.*`).
Componentes reutilizáveis: `components/shared/activityUi.tsx` (ícone/cor por tipo, `TypeBadge`) e
`components/shared/Skeletons.tsx` (`CardGridSkeleton`, `ListSkeleton`, `DetailSkeleton`, `StatsSkeleton`)
— todas as telas mostram skeleton enquanto carregam.

Para criar uma atividade com anexo/questões é preciso salvá-la primeiro (o upload usa o id):
o editor continua aberto após "Salvar" e libera essas seções.

## Observação
Os testes no navegador (sprint 11) encontraram dois problemas que afetavam estas telas e foram corrigidos lá:
as mensagens (toasts) nunca apareciam porque o `<Toaster />` não estava montado, e o layout montava cada página
duas vezes durante a animação de transição.
