# Deploy com Nginx e Docker

Este projeto usa Nginx para servir o bundle estático do frontend React/Vite, terminar TLS e fazer reverse proxy de `/api` para o backend Spring Boot.

```txt
Browser -> Nginx/frontend -> Spring Boot backend -> PostgreSQL
```

Em produção, a base de dados deve ser externa/gerida. O Postgres do `docker-compose.yml` é para desenvolvimento local.

## Artefactos

- `docker-compose.prod.yml`: stack da aplicação com frontend/Nginx e backend.
- `docker-compose.frontend-debug.yml`: frontend/Nginx para backend a correr no host/IntelliJ.
- `backend/Dockerfile`: imagem Spring Boot.
- `frontend/Dockerfile`: build Vite e imagem Nginx.
- `frontend/nginx/templates/default.conf.template`: regras Nginx.
- `scripts/dev-tls-certificates.sh`: certificados locais com `mkcert`.

## Modos de Execução

| Modo | Env template | Compose | Backend | PostgreSQL |
| --- | --- | --- | --- | --- |
| Produção | `.env.example` | `docker-compose.prod.yml` | Docker: `backend:8080` | Externo/gerido |
| Local Docker completo | `.env.local.example` | `docker-compose.prod.yml` | Docker: `backend:8080` | Docker: `postgres:5432` |
| IntelliJ debug | `.env.intellij.example` | `docker-compose.frontend-debug.yml` | Host: `host.docker.internal:8080` | Host: `localhost:5432` |

Cria sempre um `.env` na raiz a partir do template adequado:

```sh
cp .env.example .env
```

Não é necessário manter um `.env` dentro de `frontend/`; o frontend usa `/api` por defeito quando `VITE_API_BASE_URL` não está definido.

## Configuração

Variáveis principais:

```env
NGINX_SERVER_NAME=backoffice.example.com
BACKEND_UPSTREAM=backend:8080

SPRING_DATASOURCE_URL=jdbc:postgresql://db.example.com:5432/back_office
SPRING_DATASOURCE_USERNAME=back_office
SPRING_DATASOURCE_PASSWORD=change-me

APP_SESSION_COOKIE_SECURE=true
```

`BACKEND_UPSTREAM` é o destino interno do Nginx:

- `backend:8080` quando o backend corre no mesmo compose.
- `host.docker.internal:8080` quando o backend corre no host, por exemplo em debug no IntelliJ.

O backend importa `.env` e `../.env`, cobrindo working directory na raiz do repo ou em `backend/`:

```properties
spring.config.import=optional:file:.env[.properties],optional:file:../.env[.properties]
```

## Admin Bootstrap

O backend pode criar uma conta admin inicial no arranque. Está desligado por defeito.

```env
APP_BOOTSTRAP_ADMIN_ENABLED=true
APP_BOOTSTRAP_ADMIN_NAME=Admin
APP_BOOTSTRAP_ADMIN_EMAIL=admin@example.com
APP_BOOTSTRAP_ADMIN_PASSWORD=uma-password-forte
```

O bootstrap é idempotente: se já existir um user com esse email, não cria outro. Mantém estes valores em env vars, secrets ou no `.env` local; não devem ir para Flyway.

## TLS Local

Instala `mkcert` no host:

```sh
brew install mkcert
```

Gera certificados locais:

```sh
./scripts/dev-tls-certificates.sh
```

O Nginx espera:

```txt
certs/fullchain.pem
certs/privkey.pem
```

No container:

```txt
/etc/nginx/certs/fullchain.pem
/etc/nginx/certs/privkey.pem
```

Mantém `certs/` fora do Git. Em produção, monta certificados reais nestes caminhos ou adapta o volume.

## Comandos

Produção, depois de configurar `.env` e certificados:

```sh
docker compose -f docker-compose.prod.yml up -d --build
```

Local Docker completo:

```sh
cp .env.local.example .env
./scripts/dev-tls-certificates.sh
./scripts/db-bootstrap.sh
docker compose -f docker-compose.prod.yml up -d --build
```

IntelliJ debug:

```sh
cp .env.intellij.example .env
./scripts/dev-tls-certificates.sh
./scripts/db-bootstrap.sh
docker compose -f docker-compose.frontend-debug.yml up -d --build
```

Depois arranca o backend no IntelliJ e abre:

```txt
https://localhost
```

Validação e operação:

```sh
docker compose -f docker-compose.prod.yml config
docker compose -f docker-compose.prod.yml logs -f
docker compose -f docker-compose.prod.yml down
```

## Regras Nginx

- `http://...` redireciona para `https://...`.
- `/assets/*` serve ficheiros estáticos com cache longo.
- `/api` e `/api/*` fazem proxy para `BACKEND_UPSTREAM`, mantendo o prefixo `/api` esperado pelo Spring Boot.
- Restantes rotas usam `try_files $uri /index.html`, suportando refresh direto em rotas da SPA como `/login`, `/users` e `/users/1`.

## Notas de Produção

- Não exponhas PostgreSQL diretamente à internet.
- Não versiones `.env`, certificados ou passwords reais.
- Usa `APP_SESSION_COOKIE_SECURE=true` quando o acesso é feito por HTTPS.
- Revê `client_max_body_size` no Nginx se adicionares uploads grandes.
