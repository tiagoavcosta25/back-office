# back-office

## Documentacao

A documentacao tecnica esta organizada em [docs/README.md](docs/README.md).

## Correr a app localmente

Requisitos:

- Docker
- Docker Compose v2 (`docker compose`)
- Java 21
- Maven
- Node.js

Na raiz do repositório, sobe a base de dados e o pgAdmin:

```sh
./scripts/db-bootstrap.sh
```

Noutro terminal, arranca o backend. O Flyway aplica automaticamente as migrations ao arrancar:

```sh
cd backend
mvn spring-boot:run
```

Noutro terminal, arranca o frontend:

```sh
cd frontend
npm install
npm run dev
```

URLs locais:

- Frontend: `http://localhost:5173`
- API: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- pgAdmin: `http://localhost:3000`

## Base de dados local

Este repositório usa Postgres para desenvolvimento local.

### Requisitos

- Docker
- Docker Compose v2 (`docker compose`)

### Como correr

1. Liga o Docker Desktop.
2. Na raiz do repositório, executa:

```sh
./scripts/db-bootstrap.sh
```

O script sobe os containers locais de Postgres e pgAdmin e espera até a base estar pronta. O schema é criado e atualizado pelo Flyway quando o backend arranca.

Connection string local:

```txt
postgresql://back_office:back_office@localhost:5432/back_office
```

### UI local

O Docker Compose também sobe o pgAdmin, uma UI web para gerir e consultar a base de dados.

Abre:

```txt
http://localhost:3000
```

Login no pgAdmin:

```txt
Email: admin@example.com
Password: back_office
```

O servidor `back-office-local` já vem registado por defeito no pgAdmin.

Se precisares de recriar a ligação manualmente, usa estes dados:

```txt
Name: back-office-local
Host name/address: postgres
Port: 5432
Maintenance database: back_office
Username: back_office
Password: back_office
```

O pgAdmin lê esta configuração a partir do `docker-compose.yml` e substitui a lista de servidores no arranque. Isto mantém a UI local consistente para todos os ambientes de desenvolvimento.

Comandos úteis:

Abre uma consola `psql` dentro da base local:

```sh
docker compose exec postgres psql -U back_office -d back_office
```

Pára todos os containers locais, mantendo os dados:

```sh
docker compose stop
```

Se quiseres parar só o Postgres:

```sh
docker compose stop postgres
```

Remove os containers e a rede do Docker Compose, mantendo o volume com os dados locais:

```sh
docker compose down
```

Dentro do `psql`, podes listar as tabelas com:

```sql
\dt
```

Para recriar a base do zero, apagando também os dados locais:

```sh
docker compose down -v
./scripts/db-bootstrap.sh
cd backend
mvn spring-boot:run
```

## Backend Spring Boot

O backend está em `backend/` e liga-se ao Postgres local.

Antes de correr a app ou os testes, sobe a base de dados:

```sh
./scripts/db-bootstrap.sh
```

Depois corre o backend:

```sh
cd backend
mvn spring-boot:run
```

Ao arrancar, o backend aplica as migrations Flyway em `backend/src/main/resources/db/migration`.

Por defeito, o Spring Boot corre na porta `8080`, porque não existe `server.port` definido em `backend/src/main/resources/application.properties`.

Todas as rotas HTTP ficam debaixo de `/api`, definido por `server.servlet.context-path=/api`.

URL base da API:

```txt
http://localhost:8080/api
```

## Frontend React

O frontend está em `frontend/` e consome a API Spring Boot através de `/api`.

Depois de correr o backend, instala as dependências e arranca o servidor Vite:

```sh
cd frontend
npm install
npm run dev
```

URL local do frontend:

```txt
http://localhost:5173
```

Para regenerar tipos TypeScript a partir do OpenAPI do backend:

```sh
cd frontend
npm run generate:api
```

## Swagger / OpenAPI

O backend tem Swagger UI através de `springdoc-openapi`.

Depois de correr o backend, abre:

```txt
http://localhost:8080/api/swagger-ui.html
```

O documento OpenAPI em JSON fica disponível em:

```txt
http://localhost:8080/api/v3/api-docs
```

Se a porta `8080` estiver ocupada, define outra porta em `backend/src/main/resources/application.properties`:

```properties
server.port=8081
```

Nesse caso, os URLs passam a ser:

```txt
http://localhost:8081/api/swagger-ui.html
http://localhost:8081/api/v3/api-docs
```

Ou corre os testes:

```sh
cd backend
mvn test
```
