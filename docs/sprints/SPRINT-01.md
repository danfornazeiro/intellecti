# Sprint 01 — Segurança, autorização e base da API

**Período planejado:** 30/11 – 11/12/2026 · **Branch:** `sprint/01-seguranca-base`

## O que foi feito
| Item | Situação antes | Agora |
|---|---|---|
| Autorização por perfil | Qualquer usuário logado chamava qualquer rota | Rotas de professor exigem `ROLE_TEACHER`; rotas de aluno exigem `ROLE_STUDENT` |
| Isolamento de dados | Professor podia excluir/editar plano de outro; aluno abria atribuição de outro aluno; `get-all-study-plans` expunha todos os planos | Toda operação confere o dono do recurso (403 se não for) |
| Erros | Tudo virava `RuntimeException` → HTTP 500 | Respostas padronizadas 400/401/403/404/409/413 com mensagem em português |
| E-mail/usuário únicos | Só e-mail era checado; usuário duplicado estourava no banco | `409 Conflict` para os dois |
| Validação | `if (x != null)` manuais | Bean Validation (`@NotBlank`, `@Email`, `@Size`…) nos DTOs |
| CORS | `allowedOrigins("http://**")` + `allowCredentials(true)` (configuração inválida) | Origens configuráveis por `CORS_ALLOWED_ORIGINS`, com padrões |
| Fechamento automático | `@Scheduled` existia, mas faltava `@EnableScheduling` → **nunca rodava** | Roda todo dia à meia-noite (fuso `America/Sao_Paulo`) |
| Filtro JWT | Montava `"ROLE" + role` (sem `_`) | Corrigido |
| Ordenação | Dias e conteúdos voltavam em ordem aleatória | `@OrderBy` por número do dia e `orderIndex` |
| Exclusão em cascata | Excluir plano com progresso de aluno quebrava por FK | `ON DELETE CASCADE` no banco (V11) |

## Como funciona

### Autorização em duas camadas
1. **Por rota** — `config/springSecurity/SecurityConfig.java`:
   ```java
   .requestMatchers("/api/lessons/**").hasRole(TEACHER)
   .requestMatchers("/api/assignment/open/**").hasRole(STUDENT)
   ```
   Sem token → `authenticationEntryPoint` devolve 401 JSON; perfil errado → `accessDeniedHandler` devolve 403.
2. **Por dono do recurso** — nos serviços. Ex.: `LessonsService.findOwnedStudyPlan(id, username)` compara
   `studyPlan.getTeacher().getUser().getUsername()` com o usuário do token e lança `ForbiddenException`.
   No aluno, `AssignmentService.findOwnedStudentAssignment(...)` confere dono **e** se a data de início já chegou.

O usuário logado chega aos controllers como `@AuthenticationPrincipal JWTUserData user`, preenchido pelo
`SecurityFilter` a partir do token (`TokenService.validateToken`).

### Erros padronizados
`exception/GlobalExceptionHandler.java` converte as exceções em `ErrorResponse`
(`{timestamp, status, error, message, path, fields}`):
- `NotFoundException` → 404, `ForbiddenException` → 403, `ConflictException` → 409, `BadRequestException` → 400
- `MethodArgumentNotValidException` → 400 com a lista de campos inválidos em `fields`
- `BadCredentialsException` → 401 "Usuário ou senha incorretos."

### Senha e cadastro
`AuthService.validatePassword` aplica a regra (8+ caracteres e pelo menos um caractere especial) e
`createUser` checa `existsByEmailIgnoreCase` / `existsByUsernameIgnoreCase` antes de salvar com BCrypt.
O login devolve também a `role` (`LoginResponse`).

### Relógio único
`config/time/TimeConfig.java` expõe um `Clock` com o fuso de `app.timezone`. Streak, prazos e o job usam
`LocalDate.now(clock)` — o que também permite testes com data fixa.

### Fechamento diário
`AssignmentService.closeExpiredAssignments()` com `@Scheduled(cron = "0 0 0 * * *", zone = "${app.timezone}")`
busca `findByDueDateBefore(hoje)` e remove; atribuições individuais e progresso saem em cascata.

### Front-end
`frontend/src/services/http.ts` centraliza as chamadas (`apiRequest`): base URL única, token, JSON,
mensagem de erro vinda da API e logout automático em 401. Todos os `services/*.ts` passaram a usá-lo
(antes havia URL `http://localhost:8080` fixa em `studentService.ts`).

## Arquivos principais
- `backend/.../config/springSecurity/SecurityConfig.java`, `SecurityFilter.java`
- `backend/.../config/cors/CorsConfig.java`, `config/time/TimeConfig.java`
- `backend/.../exception/*`
- `backend/.../service/AuthService.java`, `LessonsService.java`, `AssignmentService.java`, `StudentService.java`
- `backend/src/main/resources/db/migration/V11__CASCADE_DELETES_AND_PROGRESS_UNIQUE.sql`
- `frontend/src/services/http.ts`
- `docs/SPRINTS.md` (planejamento das 11 sprints)

## Testes
- Unitários: `StudentServiceTest` (regras do streak), `AuthServicePasswordTest`, `AssignmentServiceTest`
  (fechamento, dono e data de início).
- API de ponta a ponta: `tests/api/smoke.py` (33 verificações de acesso e regras nesta sprint).
