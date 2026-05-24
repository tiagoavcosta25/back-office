# back-office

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

O script sobe os containers locais de Postgres e pgAdmin, espera até a base estar pronta e aplica o schema inicial de `db/init/001_initial_schema.sql`.

Connection string local:

```txt
postgresql://back_office:back_office@localhost:5432/back_office
```

### UI local

O Docker Compose também sobe o pgAdmin, uma UI web para gerir e consultar a base de dados.

Abre:

```txt
http://localhost:8080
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

Ou corre os testes:

```sh
cd backend
mvn test
```
