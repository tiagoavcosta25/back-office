# Documentacao

Indice principal da documentacao do projeto.

## Arquitetura

- [Backend plan](architecture/backend-plan.md): plano geral do backend Spring Boot, estrutura recomendada, stack e fluxo local.
- [Frontend plan](architecture/frontend-plan.md): plano geral do frontend React, stack, estrutura, rotas, API e fases de implementacao.
- [Deployment](architecture/deployment.md): deploy com Docker, Nginx, TLS, frontend estatico e reverse proxy para a API.

## Desenvolvimento

- [Desenvolvimento local](development/local-development.md): base de dados local, backend, frontend, IntelliJ, Swagger e bootstrap admin.

## Spring Boot

- [Module structure](spring-boot/module-structure.md): organizacao por modulos de dominio e responsabilidades.
- [User module example](spring-boot/user-module-example.md): exemplo completo de modulo com entity, repository, service, mapper, DTOs e controller.
- [DTO, mapper and validation](spring-boot/dto-mapper-validation.md): contratos da API, validacao e transformacao entre DTOs e entities.
- [Annotation reference](spring-boot/annotation-reference.md): referencia pratica das annotations usadas no backend e de outras annotations uteis para Spring Boot, JPA e testes.
- [Services and transactions](spring-boot/services-and-transactions.md): regras praticas para services, transacoes e updates.
- [API errors](spring-boot/api-errors.md): exceptions, `ApiError` e tratamento global de erros.
- [Testing modules](spring-boot/testing-modules.md): testes relevantes por modulo.
- [Swagger](spring-boot/swagger.md): Swagger UI, OpenAPI JSON e configuracao.

## JPA

- [Entities basics](jpa/entities-basics.md): estrutura base de uma entity, `@Entity`, `@Table`, `@Id`, colunas, timestamps e enums.
- [Relationships](jpa/relationships.md): relacoes entre entities, joins e foreign keys.
- [Lifecycle callbacks](jpa/lifecycle-callbacks.md): `@PrePersist`, `@PreUpdate`, `@PostLoad` e callbacks relacionados.
- [Mutability and domain methods](jpa/mutability-and-domain-methods.md): evitar setters livres e usar metodos de dominio.
- [Common annotations](jpa/common-annotations.md): annotations uteis como `@Transient`, `@Version`, `@Basic` e `@Lob`.
- [Advanced mapping](jpa/advanced-mapping.md): `@Embedded`, `@MappedSuperclass`, `@Convert`, `@Access` e timestamps Hibernate.
- [Transactions and managed entities](jpa/transactions-managed-entities.md): entities managed, dirty checking, flush e quando chamar `save`.
- [Equality](jpa/equality.md): `equals` e `hashCode` em entities JPA.
- [Entity checklist](jpa/entity-checklist.md): checklist para criar uma entity nova.

## Database

- [DBML syntax](database/dbml-syntax.md): sintaxe DBML usada no schema.
- [Relational practices](database/relational-practices.md): normalizacao, constraints, transacoes, locks, indices e tipos de dados.
- [Views and dashboards](database/views-and-dashboards.md): SQL com joins, JPA/JPQL, views e materialized views.
- [Flyway](database/flyway.md): migracoes versionadas de base de dados, configuracao Spring Boot e fluxo de uso.
