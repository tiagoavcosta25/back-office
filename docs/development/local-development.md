# Desenvolvimento Local

Este guia concentra o fluxo local de base de dados, backend, frontend, IntelliJ, Swagger/OpenAPI e bootstrap do admin inicial.

## Requisitos

- Docker
- Docker Compose v2 (`docker compose`)
- Java 21
- Maven
- Node.js

## Base de Dados

Na raiz do repositorio, arranca PostgreSQL e pgAdmin:

```sh
./scripts/db-bootstrap.sh
```

O script sobe os servicos locais e espera ate o PostgreSQL estar pronto. O Flyway aplica as migrations quando o backend arranca.

Connection string:

```txt
postgresql://back_office:back_office@localhost:5432/back_office
```

pgAdmin:

```txt
URL: http://localhost:3000
Email: admin@example.com
Password: back_office
```

O servidor `back-office-local` fica registado automaticamente a partir do `docker-compose.yml`.

Comandos uteis:

```sh
docker compose exec postgres psql -U back_office -d back_office
docker compose stop
docker compose stop postgres
docker compose down
```

Recriar a base local do zero:

```sh
docker compose down -v
./scripts/db-bootstrap.sh
cd backend
mvn spring-boot:run
```

Dentro do `psql`, listar tabelas:

```sql
\dt
```

## Backend

Depois de a base estar pronta:

```sh
cd backend
mvn spring-boot:run
```

Defaults:

- Base URL: `http://localhost:8080/api`
- Context path: `/api`, configurado por `server.servlet.context-path=/api`
- Base de dados: `jdbc:postgresql://localhost:5432/back_office`
- Migrations Flyway: `backend/src/main/resources/db/migration`

Testes:

```sh
cd backend
mvn test
```

Se a porta `8080` estiver ocupada, define outra porta em `backend/src/main/resources/application.properties`:

```properties
server.port=8081
```

## Frontend

Depois de o backend estar disponivel:

```sh
cd frontend
npm install
npm run dev
```

O Vite corre em:

```txt
http://localhost:5173
```

O frontend chama `/api` por defeito. Em desenvolvimento Vite, `frontend/vite.config.ts` faz proxy de `/api` para `http://localhost:8080`.

Regenerar tipos TypeScript a partir do OpenAPI:

```sh
cd frontend
npm run generate:api
```

## Swagger / OpenAPI

Swagger UI:

```txt
http://localhost:8080/api/swagger-ui.html
```

OpenAPI JSON:

```txt
http://localhost:8080/api/v3/api-docs
```

## Templates de Ambiente

Os templates ficam na raiz do repositorio:

- `.env.example`: producao/deploy com PostgreSQL externo.
- `.env.local.example`: stack Docker completo local, com backend em Docker e PostgreSQL em `postgres:5432`.
- `.env.intellij.example`: backend no host via IntelliJ, com PostgreSQL em `localhost:5432`.

O backend importa `.env` automaticamente quando o working directory for a raiz do repo ou `backend/`:

```properties
spring.config.import=optional:file:.env[.properties],optional:file:../.env[.properties]
```

Nao mantenhas `.env` dentro de `frontend/`. O frontend ja usa `/api` por defeito quando `VITE_API_BASE_URL` nao esta definido.

## Debug no IntelliJ

Usa este modo quando o backend corre no IntelliJ e o frontend/Nginx corre em Docker:

```sh
cp .env.intellij.example .env
./scripts/dev-tls-certificates.sh
./scripts/db-bootstrap.sh
docker compose -f docker-compose.frontend-debug.yml up -d --build
```

Depois arranca a aplicacao Spring Boot no IntelliJ e abre:

```txt
https://localhost
```

O container Nginx encaminha `/api` para `host.docker.internal:8080`, que corresponde ao backend a correr no host.

Se a run configuration do IntelliJ usar um working directory fora da raiz do repo ou de `backend/`, ajusta-o ou define as variaveis manualmente em `Run Configuration -> Environment variables`.

## Bootstrap Admin

O backend pode criar uma conta admin inicial no arranque. Isto fica desligado por defeito.

Define estes valores no `.env` ou em environment variables:

```env
APP_BOOTSTRAP_ADMIN_ENABLED=true
APP_BOOTSTRAP_ADMIN_NAME=Admin
APP_BOOTSTRAP_ADMIN_EMAIL=admin@example.com
APP_BOOTSTRAP_ADMIN_PASSWORD=uma-password-forte
```

O bootstrap e idempotente: se ja existir um user com esse email, nao cria outro.
