# Flyway

Flyway e uma ferramenta de migracoes de base de dados. Serve para versionar alteracoes ao schema em ficheiros SQL e aplica-las de forma ordenada, repetivel e auditavel.

Neste projeto, o backend Spring Boot ja tem Flyway configurado e as migracoes ficam em:

```txt
backend/src/main/resources/db/migration
```

A primeira migration existente e:

```txt
backend/src/main/resources/db/migration/V1__initial_schema.sql
```

## Para Que Serve

Sem uma ferramenta de migracoes, cada developer ou ambiente pode acabar com uma base de dados ligeiramente diferente. Flyway evita isso porque:

- guarda cada alteracao ao schema como um ficheiro versionado;
- aplica as migrations pela ordem da versao;
- regista o que ja foi aplicado na tabela `flyway_schema_history`;
- falha se uma migration ja aplicada for alterada depois;
- permite recriar uma base de dados a partir do historico de migrations.

Na pratica, Flyway passa a ser a fonte de verdade para a estrutura da base de dados.

## Como Funciona

Quando a aplicacao Spring Boot arranca, Flyway:

1. liga-se a base de dados configurada em `spring.datasource.*`;
2. procura migrations em `db/migration`;
3. cria a tabela `flyway_schema_history`, se ainda nao existir;
4. compara as migrations disponiveis no codigo com as migrations ja aplicadas;
5. aplica apenas as migrations novas;
6. valida checksums das migrations antigas para detetar alteracoes indevidas.

Depois disto, o Hibernate valida se as entities JPA batem certo com o schema, porque o projeto usa:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

Isto quer dizer que o Hibernate nao deve criar nem alterar tabelas. Quem altera o schema e o Flyway.

## Configuracao Neste Projeto

As dependencias estao em `backend/pom.xml`:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-flyway</artifactId>
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-database-postgresql</artifactId>
</dependency>
```

A configuracao principal esta em `backend/src/main/resources/application.properties`:

```properties
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.jpa.hibernate.ddl-auto=validate
```

`spring.flyway.enabled=true` ativa Flyway no arranque da aplicacao.

`spring.flyway.baseline-on-migrate=true` permite que Flyway assuma uma base de dados existente e nao vazia como ponto inicial. Isto e util para bases locais antigas criadas antes de Flyway ser a fonte de verdade. Em ambientes novos, Flyway cria a tabela de historico e aplica as migrations normalmente.

`spring.jpa.hibernate.ddl-auto=validate` garante que JPA apenas valida o schema.

## Nomes Das Migrations

Flyway usa uma convencao de nomes. Para migrations versionadas:

```txt
V<versao>__<descricao>.sql
```

Regras importantes:

- o ficheiro comeca por `V`;
- a versao vem a seguir, por exemplo `1`, `2`, `3` ou `202605241200`;
- depois existem dois underscores: `__`;
- a descricao deve ser curta, em minusculas, com underscores;
- a extensao e `.sql`.

Exemplos:

```txt
V1__initial_schema.sql
V2__drop_unused_user_phone_number.sql
V3__create_product_indexes.sql
V4__add_order_cancel_reason.sql
```

## Como Criar Uma Nova Migration

1. Cria um novo ficheiro em `backend/src/main/resources/db/migration`.
2. Usa a proxima versao disponivel.
3. Escreve SQL explicito para a alteracao.
4. Arranca o backend para aplicar a migration.
5. Confirma na base de dados que a alteracao existe.

Exemplo para adicionar uma coluna:

```sql
ALTER TABLE users
  ADD COLUMN last_login_at TIMESTAMP;
```

Ficheiro:

```txt
backend/src/main/resources/db/migration/V3__add_user_last_login_at.sql
```

Depois corre:

```sh
cd backend
mvn spring-boot:run
```

Ao arrancar, o backend aplica `V3__add_user_last_login_at.sql` se essa migration ainda nao existir em `flyway_schema_history`.

## Como Ver O Estado Das Migrations

Abre uma consola `psql`:

```sh
docker compose exec postgres psql -U back_office -d back_office
```

Consulta o historico do Flyway:

```sql
SELECT installed_rank, version, description, type, script, installed_on, success
FROM flyway_schema_history
ORDER BY installed_rank;
```

Tambem podes listar tabelas:

```sql
\dt
```

## Regras Praticas

- Nunca edites uma migration que ja foi aplicada noutra maquina, em staging ou em producao.
- Para corrigir uma migration antiga, cria uma nova migration.
- Mantem cada migration pequena e focada numa alteracao.
- Escreve SQL compativel com PostgreSQL, porque a base local usa Postgres.
- Nao uses Hibernate para gerar schema automaticamente em desenvolvimento partilhado.
- Se mudares uma entity JPA de forma persistente, cria tambem a migration correspondente.
- Evita misturar mudancas de schema e grandes cargas de dados no mesmo ficheiro.
- Para tabelas grandes, prefere mudancas em passos pequenos e compativeis com versoes anteriores.

## Exemplo De Fluxo

Imagina que queres guardar a razao de cancelamento numa encomenda.

Fluxo seguro:

1. cria uma migration para adicionar a coluna nullable;
2. preenche valores para registos existentes;
3. cria outra migration para aplicar `NOT NULL`, se a regra de negocio exigir;
4. atualiza a entity JPA;
5. corre os testes e arranca a aplicacao.

Exemplo:

```sql
ALTER TABLE orders
  ADD COLUMN cancel_reason VARCHAR(255);

UPDATE orders
SET cancel_reason = 'not_provided'
WHERE state = 'CANCELED'
  AND cancel_reason IS NULL;

ALTER TABLE orders
  ALTER COLUMN cancel_reason SET NOT NULL;
```

Para uma base pequena, isto pode estar numa migration. Para uma base grande ou em producao, separa em passos menores.

## Problemas Comuns

### Alterei Uma Migration Antiga E Agora Falha

Flyway guarda um checksum de cada migration aplicada. Se o ficheiro mudar depois, o checksum deixa de bater certo e o arranque falha.

A solucao normal e repor o ficheiro antigo e criar uma nova migration com a correcao.

### A Entity Existe Mas A Tabela Nao

Com `spring.jpa.hibernate.ddl-auto=validate`, o Hibernate nao cria a tabela. Cria uma migration Flyway para essa tabela.

### A Migration Corre Localmente Mas Falha Noutro Ambiente

Verifica:

- se a migration depende de dados que so existem localmente;
- se usa SQL especifico de uma versao diferente de PostgreSQL;
- se a ordem das migrations esta correta;
- se alguem alterou uma migration ja aplicada.

## Relacao Com O Script Local

O script `scripts/db-bootstrap.sh` sobe o Postgres local e o pgAdmin, e espera ate a base estar pronta. Ele nao aplica SQL de schema.

O schema e criado quando o backend arranca e o Flyway aplica as migrations em `backend/src/main/resources/db/migration`.

Como `spring.flyway.baseline-on-migrate=true` esta ativo, uma base de dados local antiga e nao vazia pode ser marcada como baseline e Flyway pode nao executar `V1__initial_schema.sql`. Isto e esperado para bases que nasceram a partir do script antigo, antes de Flyway ser a fonte de verdade.

Para trabalho novo, prefere adicionar alteracoes em novas migrations Flyway dentro de `backend/src/main/resources/db/migration`. Assim, o backend consegue aplicar e validar o schema quando arranca.

Se a base local ficar inconsistente durante desenvolvimento, podes recria-la:

```sh
docker compose down -v
./scripts/db-bootstrap.sh
cd backend
mvn spring-boot:run
```
