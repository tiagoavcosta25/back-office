# Plano para Backend Spring Boot

## Objetivo

Criar uma app Spring Boot para atuar sobre a base de dados Postgres local deste repositório.

Nesta fase, faz sentido manter o backend no mesmo repositório. A base de dados, o schema, a documentação e a API ainda estão a evoluir em conjunto, por isso um monorepo simples reduz fricção no desenvolvimento local.

## Estrutura recomendada

O repositório deve manter uma separação simples entre infraestrutura local, schema, documentação e backend:

```txt
back-office/
  docker-compose.yml
  schema/
    database-schema.dbml
  docs/
  backend/
    pom.xml
    src/
```

O backend deve ficar dentro de `backend/`, em vez de ficar diretamente na raiz. A raiz continua reservada para infraestrutura local, schema e documentação.

Dentro do backend, a estrutura deve seguir módulos de domínio, porque o schema atual já tem fronteiras claras entre utilizadores, produtos, preços, encomendas e licenças. Isto evita uma organização por camadas globais como `controllers/`, `services/` e `repositories/`, que tende a espalhar a lógica de cada feature por vários diretórios.

```txt
backend/src/main/java/com/costat/backoffice/
  BackOfficeApplication.java

  auth/
    SessionAuthFilter.java
    SessionCookieFactory.java

  session/
    Session.java
    SessionRepository.java
    SessionService.java
    SessionController.java
    dto/

  user/
    User.java
    UserType.java
    UserRepository.java
    UserService.java
    UserController.java
    dto/

  product/
    Product.java
    ProductRepository.java
    ProductService.java
    ProductController.java
    dto/

  pricing/
    ProductPriceHistory.java
    ProductPriceHistoryRepository.java
    ProductPriceService.java
    dto/

  order/
    Order.java
    OrderState.java
    OrderRepository.java
    OrderService.java
    OrderController.java
    dto/

  license/
    License.java
    LicenseState.java
    LicenseRepository.java
    LicenseService.java
    LicenseController.java
    dto/

  dashboard/
    DashboardController.java
    DashboardService.java
    DashboardQueryRepository.java
    dto/

  common/
    ApiError.java
    GlobalExceptionHandler.java
    ClockConfig.java
```

Responsabilidades por módulo:

- `user`: gere utilizadores, tipos `ADMIN`/`CLIENT`, dados de contacto e, mais tarde, autenticação/autorização.
- `auth`: contem infraestrutura transversal de autenticacao HTTP, como filtros e cookies; pode depender de `session`, mas os modulos de dominio nao devem depender de filtros HTTP.
- `session`: gere sessoes persistidas, validacao de sessao, expiracao e logout.
- `product`: gere o catálogo de produtos, descrição, preço atual e moeda.
- `pricing`: regista alterações de preço dos produtos e deve ser usado pelo `ProductService` quando o preço muda.
- `order`: cria encomendas para um utilizador e produto, guarda o snapshot de preço/moeda no momento da compra e gere os estados `CREATED`, `COMPLETED`, `CANCELED` e `REFUNDED`.
- `license`: gere licenças associadas a encomendas concluídas e os estados `ACTIVE`/`DISABLED`.
- `dashboard`: expõe leituras de backoffice que juntam vários módulos, como users com totais de orders, orders com dados de produto e métricas agregadas. Deve devolver DTOs de leitura e não conter regras de negócio de escrita.
- `common`: contém código transversal, como tratamento global de erros, modelos de erro da API e configuração comum.

O módulo `dashboard` deve começar com queries no backend. Se uma query ficar grande, estável e repetida, pode ser promovida para uma `view` na base de dados através de uma migration Flyway. Uma view normal organiza a query, mas não guarda os dados nem é automaticamente mais rápida.

Exemplo de fluxo entre módulos:

```txt
OrderService.createOrder(userId, productId)
  -> lê User
  -> lê Product
  -> cria Order com price/currency atuais do Product
  -> state = CREATED

OrderService.completeOrder(orderId)
  -> muda Order para COMPLETED
  -> chama LicenseService.createForOrder(order)
```

Para já, não é necessário separar cada módulo em `domain/`, `application/`, `infrastructure/` e `api/`. Essa separação só deve ser introduzida quando a lógica de um módulo crescer o suficiente para justificar mais estrutura.

## Stack recomendada

- Spring Boot 3
- Java 21
- Maven
- Spring Web
- Spring Data JPA
- PostgreSQL Driver
- Flyway para migrations

Maven é uma escolha conservadora e simples para começar. Gradle também serve, mas só vale a pena se houver preferência clara por ele.

## Gestão do schema

A gestão do schema deve ficar no Flyway:

```txt
backend/src/main/resources/db/migration/V1__initial_schema.sql
```

Assim:

- Flyway passa a criar e atualizar o schema.
- O Docker Compose continua responsável por subir Postgres e pgAdmin.
- O script de bootstrap não aplica SQL diretamente.

## Fluxo local esperado

1. Subir Postgres e pgAdmin:

```sh
./scripts/db-bootstrap.sh
```

2. Correr o backend Spring Boot:

```sh
cd backend
./mvnw spring-boot:run
```

3. A aplicação liga-se ao Postgres local com:

```txt
postgresql://back_office:back_office@localhost:5432/back_office
```

4. O pgAdmin continua disponível em:

```txt
http://localhost:3000
```

## Próximos passos

1. Criar os packages de domínio dentro de `com.costat.backoffice`.
2. Criar os enums Java correspondentes aos enums da base de dados: `UserType`, `OrderState` e `LicenseState`.
3. Criar as entidades JPA para `users`, `products`, `products_price_history`, `orders` e `licenses`.
4. Criar repositories para cada entidade.
5. Criar services com os fluxos iniciais de negócio, começando por produtos, encomendas e licenças.
6. Criar DTOs e controllers apenas para os casos de uso que a API precisa expor primeiro.
7. Adicionar tratamento global de erros em `common/`.
8. Adicionar testes focados nos fluxos principais: criação de produto, alteração de preço, criação/conclusão de encomenda e criação de licença.
