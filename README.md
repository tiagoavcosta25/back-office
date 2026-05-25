# back-office

Aplicacao de back-office com backend Spring Boot, frontend React/Vite, PostgreSQL e deploy Docker/Nginx.

## Documentacao

A documentacao tecnica comeca em [docs/README.md](docs/README.md).

Docs principais:

- [Desenvolvimento local](docs/development/local-development.md): base de dados local, backend, frontend, IntelliJ, Swagger e bootstrap admin.
- [Deployment](docs/architecture/deployment.md): Docker, Nginx, TLS, templates de ambiente e modos de execucao.
- [Backend plan](docs/architecture/backend-plan.md): arquitetura do backend e convencoes de modulos.
- [Frontend plan](docs/architecture/frontend-plan.md): arquitetura do frontend, rotas e API.

## Quickstart Local

Requisitos:

- Docker e Docker Compose v2 (`docker compose`)
- Java 21
- Maven
- Node.js

Arranca a base de dados e o pgAdmin:

```sh
./scripts/db-bootstrap.sh
```

Arranca o backend:

```sh
cd backend
mvn spring-boot:run
```

Arranca o frontend:

```sh
cd frontend
npm install
npm run dev
```

URLs locais:

| Servico | URL |
| --- | --- |
| Frontend | `http://localhost:5173` |
| API | `http://localhost:8080/api` |
| Swagger UI | `http://localhost:8080/api/swagger-ui.html` |
| pgAdmin | `http://localhost:3000` |

## Quickstart Deploy

Stack Docker local com HTTPS:

```sh
cp .env.local.example .env
./scripts/dev-tls-certificates.sh
./scripts/db-bootstrap.sh
docker compose -f docker-compose.prod.yml up -d --build
```

Backend em debug no IntelliJ com frontend/Nginx em Docker:

```sh
cp .env.intellij.example .env
./scripts/dev-tls-certificates.sh
./scripts/db-bootstrap.sh
docker compose -f docker-compose.frontend-debug.yml up -d --build
```

Depois arranca a app Spring Boot no IntelliJ e abre `https://localhost`.

Para producao, usa `.env.example`, certificados TLS reais em `certs/fullchain.pem` e `certs/privkey.pem`, e uma base PostgreSQL externa. Detalhes em [Deployment](docs/architecture/deployment.md).
