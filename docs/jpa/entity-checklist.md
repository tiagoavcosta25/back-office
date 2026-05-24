# Checklist para criar uma entity

1. Criar a classe no package do domínio.
2. Adicionar `@Entity` e `@Table(name = "...")`.
3. Mapear o `id` com `@Id`.
4. Definir se o UUID é gerado por `@GeneratedValue(strategy = GenerationType.UUID)` ou manualmente.
5. Usar `UUID` para colunas `UUID`.
6. Usar `BigDecimal` para preços.
7. Usar `LocalDateTime` para `TIMESTAMP`.
8. Usar `@Enumerated(EnumType.STRING)` para enums.
9. Para enums nativos do Postgres, adicionar `@JdbcType(PostgreSQLEnumJdbcType.class)` e `columnDefinition`.
10. Mapear cada coluna com `@Column`.
11. Mapear foreign keys com `@ManyToOne`, `@OneToOne` e `@JoinColumn`.
12. Usar `fetch = FetchType.LAZY` em relações.
13. Criar um construtor `protected` sem argumentos.
14. Criar construtores ou métodos de domínio para estados válidos.
15. Criar getters.
16. Evitar setters públicos desnecessários.
17. Usar callbacks como `@PrePersist` e `@PreUpdate` para timestamps quando fizer sentido.
18. Usar `@Transient` apenas para campos que existem em memória e não devem ir para a base de dados.
19. Considerar `@MappedSuperclass` só quando houver repetição real de campos comuns.
20. Considerar `@Convert` quando um campo simples da base de dados deve ser representado por um tipo Java mais forte.
21. Usar anotações de validação quando o campo precisar de proteção adicional: ver [Annotations de validação](../spring-boot/validation-annotations.md).
22. Criar o repository como interface que estende `JpaRepository`.
