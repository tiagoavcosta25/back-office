# Checklist para Criar um Novo Modulo

1. Criar package do dominio, por exemplo `product`.
2. Criar entity JPA com `@Entity`, `@Table`, `@Id` e `@Column`.
3. Criar enums Java se a tabela usar enums PostgreSQL.
4. Criar repository como interface que extende `JpaRepository`.
5. Criar DTOs separados para create, update e response.
6. Criar mapper manual entre entity e response DTO.
7. Criar service com `@Transactional`.
8. Criar controller com endpoints REST.
9. Adicionar exceptions especificas se fizer sentido.
10. Adicionar testes para regras principais.
