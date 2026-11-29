# Sprint 05 — Biblioteca de atividades (back-end)

**Período planejado:** 25/01 – 05/02/2027 · **Branch:** `sprint/05-biblioteca-atividades`

## O que foi feito
Estrutura pedida em "Atividades na plataforma":
- **Abas** (`ActivityCategory`): `GRAMMAR` (Gramática), `VOCABULARY` (Vocabulário), `SKILLS`.
- **Pastas por tema** (`ActivityTopic`), com público-alvo (`KIDS`, `TEENS`, `ADULTS`, `ALL`) —
  ex.: "Present Perfect", "Wild Animals (kids)".
- **Tipos de atividade** (`ActivityType`):

| Tipo | Uso |
|---|---|
| `EXPLANATION` | Explicação do tema |
| `VIDEO` | Vídeo curto (link YouTube/Vimeo ou arquivo) |
| `WRITING_EXERCISE` | Exercício online — o aluno escreve na plataforma |
| `WORDWALL_GAME` | Jogo do Wordwall (link de acesso obrigatório) |
| `NOTEBOOK_EXERCISE` | Exercício para fazer no caderno (aluno envia foto) |
| `QUIZ` | Quiz |
| `KNOWLEDGE_TEST` | Teste de conhecimento |

- Cada atividade tem pontos, data de início, prazo, marcação de **revisão semanal**, status
  rascunho/publicada, ordem e anexos.
- Migração: `V15__CREATE_ACTIVITY_LIBRARY.sql` (com `CHECK` nos enums e `due_date >= available_at`).

## Endpoints
**Professor** — `controller/TeacherActivityController.java` (`/api/teacher/activities`):
`GET/POST /topics`, `GET/PUT/DELETE /topics/{id}`, `POST /topics/{id}/activities`,
`GET/PUT/DELETE /{activityId}`, `POST /{activityId}/files`.

**Aluno** — `controller/StudentActivityController.java` (`/api/student/activities`):
`GET /topics?category=`, `GET /topics/{id}`, `GET /{activityId}` — **somente publicadas**.

## Como funciona
- `service/activities/ActivityLibraryService.applyActivity` valida as regras: link `http(s)` válido,
  Wordwall exige link, prazo ≥ início, revisão semanal exige as duas datas; o tipo não pode mudar depois de criado.
- Aluno só enxerga pastas com pelo menos uma atividade publicada:
  ```java
  @Query("select distinct t from ActivityTopic t join t.activities a where a.status = :status ...")
  List<ActivityTopic> findVisibleTopics(...)   // ActivityTopicRepository
  ```
- `dto/activities/ActivityMapper.embedUrl` transforma links conhecidos em endereço de iframe:
  YouTube (`watch?v=`, `youtu.be`, `shorts`) → `youtube.com/embed/ID`; Vimeo → `player.vimeo.com/video/ID`;
  Wordwall só quando já é um link `/embed/`. O DTO também informa `locked` (antes do início) e `closed` (após o prazo).
- Anexos de atividade: `stored_file.activity_id`; `FileAccessService.canReadActivity` libera para o professor
  dono e para qualquer aluno **se** a atividade estiver publicada.

## Testes
`ActivityMapperTest` (conversão de links) e `tests/api/smoke_s5.py` (validações, rascunho invisível ao aluno,
dono, anexos).
