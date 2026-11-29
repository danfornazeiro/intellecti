# Intellecti

Plataforma de estudos de inglês com perfis de **professor** e **aluno**: planos de estudo, atribuições com
progresso, biblioteca de atividades (Gramática, Vocabulário, Skills), quizzes, entregas com foto, revisão
semanal valendo pontos, ranking e sequência de estudos (streak).

| Parte | Tecnologia |
|---|---|
| `backend/` | Java 21, Spring Boot 4, Spring Security (JWT), JPA/Hibernate, Flyway, PostgreSQL, Swagger |
| `frontend/` | React 19, TypeScript, Vite, Tailwind, React Router |
| `docs/` | Planejamento das sprints e documentação de cada entrega |
| `tests/api/` | Testes de ponta a ponta da API (Python, sem dependências) |

## Como rodar localmente

### 1. Banco de dados
```bash
docker run -d --name intellecti-pg -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=intellecti -p 5432:5432 postgres:16-alpine
```

### 2. Backend (porta 8080)
```bash
cd backend
export DATABASE_URL=jdbc:postgresql://localhost:5432/intellecti
export DATABASE_NAME=postgres          # usuário do banco
export DATABASE_PASSWORD=postgres
export JWT_SECRET=troque-este-segredo
./mvnw spring-boot:run
```
As migrações do Flyway (`backend/src/main/resources/db/migration`) criam todas as tabelas.
Swagger: http://localhost:8080/swagger-ui.html

Variáveis opcionais:

| Variável | Padrão | Uso |
|---|---|---|
| `PORT` | `8080` | Porta HTTP |
| `CORS_ALLOWED_ORIGINS` | `*` | Origens do front, separadas por vírgula (aceita `https://*.vercel.app`) |
| `APP_TIMEZONE` | `America/Sao_Paulo` | Fuso para streak, prazos e fechamento diário |
| `MAX_FILE_SIZE` / `MAX_REQUEST_SIZE` | `10MB` / `25MB` | Limite de anexos |
| `SHOW_SQL` | `false` | Log das queries |

### 3. Frontend (porta 5173)
```bash
cd frontend
npm install
npm run dev            # proxy /api -> http://localhost:8080 (mude com VITE_PROXY_TARGET)
```
Em produção, defina `VITE_API_BASE_URL` (ex.: `https://intellecti.onrender.com/api`) antes do `npm run build`.

### 4. Testes
```bash
cd backend && ./mvnw test                                  # testes unitários
python tests/api/smoke.py http://localhost:8080/api s2 s3 s4 s5 s6 s7 s10   # API de ponta a ponta (usa um banco de teste!)
```

## Primeiros passos na plataforma
1. Cadastre um professor e um aluno (senha: 8+ caracteres com um caractere especial).
2. Professor → **Atividades** → "Criar pastas de exemplo" (Present Perfect e Wild Animals).
3. Professor → **Study Plans** → crie um plano, publique-o e atribua em **Assignments**.
4. Aluno → **Atividades** (revisão da semana, abas e pastas) e **My Assignments**.

Detalhes de cada sprint em [`docs/`](docs/SPRINTS.md).
