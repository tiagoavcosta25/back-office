# Views e Dashboards

Uma `view` é um `SELECT` guardado na base de dados com um nome. Parece uma tabela quando fazes queries, mas numa view normal os dados não ficam guardados numa tabela nova.

Exemplo:

```sql
CREATE VIEW dashboard_orders AS
SELECT
  o.id AS order_id,
  u.name AS user_name,
  u.email AS user_email,
  p.name AS product_name,
  o.price,
  o.currency,
  o.state,
  o.created_at
FROM orders o
JOIN users u ON u.id = o.user_id
JOIN products p ON p.id = o.product_id;
```

Depois podes consultar:

```sql
SELECT *
FROM dashboard_orders;
```

Isto é parecido com escrever o `SELECT` completo diretamente. O Postgres guarda a definição da view e expande-a quando a consultas. Por isso, uma view normal:

- organiza queries grandes;
- dá um nome estável a um relatório;
- ajuda a esconder joins e agregações repetidas;
- não é cache;
- não é automaticamente mais rápida;
- continua a depender dos índices das tabelas reais.

Para dashboards no início do projeto, começa normalmente com queries no backend e DTOs de leitura. É mais fácil mudar nomes, campos, filtros e joins enquanto ainda estás a descobrir o ecrã.

Exemplo de módulo de dashboard no backend:

```txt
dashboard/
  DashboardController.java
  DashboardService.java
  DashboardQueryRepository.java
  dto/
    DashboardSummaryResponse.java
    DashboardOrderRowResponse.java
    DashboardUserRowResponse.java
```

## SQL com Joins vs JPA

Exemplo de uma listagem de orders para dashboard, com dados da encomenda, do utilizador e do produto.

Em SQL direto:

```sql
SELECT
  o.id AS order_id,
  u.name AS user_name,
  u.email AS user_email,
  p.name AS product_name,
  o.price,
  o.currency,
  o.state,
  o.created_at
FROM orders o
JOIN users u ON u.id = o.user_id
JOIN products p ON p.id = o.product_id
WHERE o.created_at >= :from
ORDER BY o.created_at DESC
LIMIT :limit OFFSET :offset;
```

Em JPA, se a entity `Order` tiver relações para `User` e `Product`, a query fica em JPQL usando nomes de classes e campos Java, não nomes de tabelas e colunas:

```java
public record DashboardOrderRowResponse(
        UUID orderId,
        String userName,
        String userEmail,
        String productName,
        BigDecimal price,
        String currency,
        OrderState state,
        LocalDateTime createdAt
) {
}
```

```java
public interface DashboardQueryRepository extends Repository<Order, UUID> {

    @Query("""
            select new com.costat.backoffice.dashboard.dto.DashboardOrderRowResponse(
                o.id,
                u.name,
                u.email,
                p.name,
                o.price,
                o.currency,
                o.state,
                o.createdAt
            )
            from Order o
            join o.user u
            join o.product p
            where o.createdAt >= :from
            order by o.createdAt desc
            """)
    Page<DashboardOrderRowResponse> findOrderRows(
            LocalDateTime from,
            Pageable pageable
    );
}
```

A diferença principal:

- SQL fala diretamente de tabelas e colunas: `orders`, `user_id`, `created_at`.
- JPQL fala de entities e campos Java: `Order`, `o.user`, `createdAt`.
- No SQL escreves a condição do join: `JOIN users u ON u.id = o.user_id`.
- No JPQL usas a relação mapeada na entity: `join o.user u`.
- Para dashboard, normalmente devolves DTOs, não entities completas.

Isto assume que `Order` tem algo deste género:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "product_id", nullable = false)
private Product product;
```

Se ainda não quiseres mapear relações JPA entre entities, também podes usar `nativeQuery = true` e escrever SQL puro no repository:

```java
@Query(value = """
        SELECT
          o.id AS orderId,
          u.name AS userName,
          u.email AS userEmail,
          p.name AS productName,
          o.price AS price,
          o.currency AS currency,
          o.state AS state,
          o.created_at AS createdAt
        FROM orders o
        JOIN users u ON u.id = o.user_id
        JOIN products p ON p.id = o.product_id
        WHERE o.created_at >= :from
        ORDER BY o.created_at DESC
        """, nativeQuery = true)
Page<DashboardOrderRowProjection> findOrderRowsNative(
        LocalDateTime from,
        Pageable pageable
);
```

Para queries de dashboard, usa paginação desde o início. Evita endpoints que devolvem todas as orders sem limite.

Usa views quando a query já estiver mais estável ou quando fizer sentido tratá-la como um relatório com contrato próprio.

Bons candidatos para views neste projeto:

- lista de orders para dashboard com dados de `orders`, `users` e `products`;
- estatísticas por utilizador;
- resumo de receita por estado da encomenda;
- relatório de licenças ativas/inativas.

Exemplo de view mais útil, porque já representa um relatório:

```sql
CREATE VIEW dashboard_user_stats AS
SELECT
  u.id AS user_id,
  u.name,
  u.email,
  COUNT(o.id) AS total_orders,
  COALESCE(SUM(o.price), 0) AS total_spent,
  MAX(o.created_at) AS last_order_at
FROM users u
LEFT JOIN orders o ON o.user_id = u.id
GROUP BY u.id, u.name, u.email;
```

Neste caso, `dashboard_user_stats` passa a ser uma leitura com significado próprio: estatísticas de utilizadores para backoffice.

Ponto em que começa a valer a pena uma view:

- a query já não muda todas as semanas;
- aparece em mais do que um endpoint, job ou relatório;
- tem muitos joins/agregações e está a poluir o repository;
- queres que a base de dados tenha um contrato de leitura com nome próprio;
- queres consultar o mesmo relatório fora da app, por exemplo no pgAdmin ou numa ferramenta de reporting.

Se é só uma listagem de dashboard ainda em evolução, fica melhor como query JPA/SQL no backend.

## Materialized Views

Uma `materialized view` é diferente de uma view normal: guarda fisicamente o resultado da query. Isto pode acelerar relatórios pesados, mas o resultado pode ficar desatualizado até fazeres refresh.

Exemplo:

```sql
CREATE MATERIALIZED VIEW dashboard_user_stats_mv AS
SELECT
  u.id AS user_id,
  u.name,
  u.email,
  COUNT(o.id) AS total_orders,
  COALESCE(SUM(o.price), 0) AS total_spent,
  MAX(o.created_at) AS last_order_at
FROM users u
LEFT JOIN orders o ON o.user_id = u.id
GROUP BY u.id, u.name, u.email;
```

Para atualizar:

```sql
REFRESH MATERIALIZED VIEW dashboard_user_stats_mv;
```

Usa materialized views só quando:

- o relatório é pesado;
- os dados não precisam de estar sempre ao segundo;
- tens uma estratégia clara para fazer refresh;
- já mediste que a query normal está lenta.

Ponto em que começa a valer a pena uma materialized view:

- a query lê muitas linhas e faz agregações caras;
- mesmo com bons índices, a query continua lenta;
- o dashboard pode mostrar dados com algum atraso;
- consegues fazer refresh num horário ou evento controlado;
- queres acelerar leituras sacrificando atualização imediata.

Exemplo: um dashboard com receita por dia, produto e estado da encomenda sobre milhões de orders pode justificar uma materialized view. Uma listagem paginada das últimas orders normalmente não justifica.

Regra prática:

- dashboard ainda a mudar muito -> query no backend;
- query de leitura estável e repetida -> view;
- relatório pesado e aceitavelmente desatualizado -> materialized view;
- problema de performance simples -> começa por índices, paginação e filtros, não por views.
