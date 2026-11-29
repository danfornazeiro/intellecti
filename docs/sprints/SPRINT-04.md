# Sprint 04 — Anexos de arquivos

**Período planejado:** 11/01 – 22/01/2027 · **Branch:** `sprint/04-arquivos`

## O que foi feito
- Upload, download e remoção de arquivos com controle de acesso.
- Professor anexa arquivos aos conteúdos dos planos de estudo (nas sprints 05 e 06 o mesmo mecanismo
  passou a servir as **atividades** e as **entregas dos alunos**).
- Tipos aceitos: PDF, TXT/CSV, Word/PowerPoint/Excel/ODT, PNG/JPG/GIF/WEBP/HEIC, MP3/WAV/M4A/OGG, MP4/WEBM/MOV.
- Limite: 10 MB por arquivo (`MAX_FILE_SIZE`) e 25 MB por requisição (`MAX_REQUEST_SIZE`).

## Decisão de armazenamento
Os bytes ficam no PostgreSQL (`bytea`, tabela `stored_file` — `V14__CREATE_STORED_FILE.sql`).
O backend roda no Render, cujo disco é **apagado a cada deploy**; salvar em pasta local perderia os
arquivos. O serviço (`FileStorageService`) é isolado, então trocar por S3/Supabase Storage depois só
muda esta classe.

## Endpoints
| Método | Rota | Quem |
|---|---|---|
| POST (multipart `file`) | `/api/lessons/content/{contentId}/files` | professor dono |
| GET | `/api/lessons/content/{contentId}/files` | professor dono |
| GET | `/api/files/{id}` (`?download=true` força download) | quem tem acesso |
| DELETE | `/api/files/{id}` | somente quem enviou |

## Como funciona
- `models/files/StoredFile` guarda metadados + bytes. O dono é indicado por **uma** das colunas
  `content_id`, `activity_id` ou `submission_id` (FKs com `ON DELETE CASCADE`: apagar o conteúdo apaga o arquivo).
- Listagens nunca carregam os bytes: usam a projeção `StoredFileInfo` (`findByContentIdIn...`).
- `service/files/FileStorageService.store(file, uploader, owner)` valida vazio, tamanho e extensão
  (mapa `ALLOWED_TYPES`), limpa o nome (`sanitizeName`) e recebe um `Consumer` que define o dono:
  ```java
  fileStorageService.store(file, uploader, stored -> stored.setContentId(content.getId()));
  ```
- `service/files/FileAccessService.checkCanRead` decide o acesso: quem enviou; para conteúdo, o
  professor dono do plano ou um aluno com atribuição daquele plano
  (`existsByStudentUserUsernameAndAssignmentStudyPlanId`).
- `controller/FileController.download` devolve `Content-Disposition` inline para imagem/áudio/vídeo/PDF
  e `X-Content-Type-Options: nosniff`.
- `StudyPlanMapper` busca os anexos de todos os conteúdos do plano em **uma** consulta (`groupByContent`).

## Front-end
- `services/fileService.ts`: `uploadFile`, `openAttachment` (baixa com o token e abre o blob), `deleteAttachment`.
- `components/shared/Attachments.tsx`: `FileUploadButton` (vários arquivos, checa 10 MB antes de enviar) e
  `AttachmentList` (abrir, baixar, remover). Usados no editor do professor e no card de conteúdo do aluno.

## Testes
`tests/api/smoke_s4.py`: upload, extensão proibida (400), arquivo grande (413), professor alheio (403),
aluno sem atribuição (403), sem token (401), remoção só por quem enviou.
