# Annotations de Validacao

Este guia resume as annotations de `jakarta.validation` mais usadas neste projeto.

Regra base:

- `@Column(nullable = false)` protege a base de dados.
- `@NotNull` protege o objeto Java.
- `@Size`, `@Min`, `@Max`, `@Pattern`, etc. validam o valor antes de chegar ao repository.

Usa validação nos DTOs para input HTTP. Nas entities, usa-a quando também queres proteger o estado interno do domínio.

## String

Para texto:

- `@NotBlank`: não aceita `null`, vazio ou só espaços.
- `@NotEmpty`: não aceita `null` nem string vazia.
- `@Size(max = 255)`: limita tamanho.
- `@Email`: valida formato de email.
- `@Pattern(regexp = "...")`: valida formato customizado.

Exemplo:

```java
@NotBlank
@Size(max = 255)
private String name;
```

Para colunas como `VARCHAR(255)` ou `VARCHAR(20)`, usa normalmente `@NotBlank` ou `@NotEmpty` mais `@Size(max = ...)`.

## UUID e enums

Para valores que não são texto mas são obrigatórios:

- `@NotNull`: para `UUID`, enums e outros tipos referenciais.

Exemplo:

```java
@NotNull
private UUID userId;
```

```java
@NotNull
private UserType userType;
```

## Inteiros

Para `int`, `Integer`, `long`, `Long`, `short`, `Short`:

- `@Min(n)`: valor mínimo inclusivo.
- `@Max(n)`: valor máximo inclusivo.
- `@Positive`: maior que zero.
- `@PositiveOrZero`: maior ou igual a zero.
- `@Negative`: menor que zero.
- `@NegativeOrZero`: menor ou igual a zero.

Exemplo:

```java
@NotNull
@Min(1)
@Max(86400)
private Integer ttl;
```

Se a coluna for `INT` na base de dados, o tipo Java mais normal é `Integer`, não `short`.

## Decimais

Para `BigDecimal`:

- `@DecimalMin("0.00")`: mínimo decimal inclusivo.
- `@DecimalMax("9999.99")`: máximo decimal inclusivo.
- `@Digits(integer = 8, fraction = 2)`: limita dígitos inteiros e casas decimais.

Exemplo:

```java
@NotNull
@DecimalMin(value = "0.00")
@Digits(integer = 8, fraction = 2)
private BigDecimal price;
```

Isto é útil para valores como `DECIMAL(10, 2)` ou `NUMERIC(10, 2)`.

## Datas e horas

Para `LocalDate`, `LocalDateTime`, `Instant`, `OffsetDateTime`:

- `@NotNull`: obrigatório.
- `@Past`: tem de ser no passado.
- `@PastOrPresent`: passado ou agora.
- `@Future`: tem de ser no futuro.
- `@FutureOrPresent`: futuro ou agora.

Exemplo:

```java
@NotNull
@Future
private LocalDateTime expiresAt;
```

## Boolean

Para `Boolean`:

- `@NotNull` se o campo não pode ser `null`.

Para `boolean` primitivo, `null` não existe.

Exemplo:

```java
@NotNull
private Boolean enabled;
```

## Coleções

Para `List`, `Set` e outras coleções:

- `@NotNull`: a coleção tem de existir.
- `@NotEmpty`: a coleção não pode estar vazia.
- `@Size(min = ..., max = ...)`: limita quantidade de elementos.

Exemplo:

```java
@NotEmpty
@Size(max = 10)
private List<UUID> productIds;
```

## Resumo prático

- `String` -> `@NotBlank`, `@Size`, `@Email`, `@Pattern`
- `UUID` / enum -> `@NotNull`
- inteiros -> `@Min`, `@Max`, `@Positive`, `@PositiveOrZero`
- `BigDecimal` -> `@DecimalMin`, `@DecimalMax`, `@Digits`
- datas -> `@Past`, `@Future`, `@PastOrPresent`, `@FutureOrPresent`
- coleções -> `@NotEmpty`, `@Size`

As annotations de validação não substituem os constraints da base de dados. A regra certa é usar as duas camadas quando fizer sentido.

## Valores Default

`jakarta.validation` não define valores default. Validar e dar default são coisas diferentes.

Os defaults reais neste projeto podem vir de três sítios:

- inicializador do campo em Java;
- migration SQL na base de dados;
- valor enviado explicitamente pelo service.

Exemplos:

```java
private Boolean enabled = true;
```

```java
private Integer ttl = 3600;
```

```sql
ALTER TABLE products
  ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';
```

Regra prática:

- usa default em Java para valores de domínio simples e locais;
- usa default na base de dados quando o valor precisa de existir mesmo fora da aplicação;
- não uses default para esconder regra de negócio importante.

### Exemplo: `ttl`

Para o `ttl` de uma sessão, o default deve ficar na configuração da aplicação ou no service, não na annotation de validação.

Motivo:

- `ttl` é uma política da aplicação;
- pode variar por ambiente;
- a base de dados deve só garantir que o valor existe e é válido.

Exemplo de configuração:

```properties
app.session.default-ttl-seconds=3600
```

Exemplo de uso no service:

```java
@Value("${app.session.default-ttl-seconds:3600}")
private int defaultTtlSeconds;

public Session createSession(User user) {
    Session session = new Session();
    session.setUser(user);
    session.setTtl(defaultTtlSeconds);
    return session;
}
```

Se o valor tivesse de existir mesmo fora da aplicação, aí o default podia viver na migration SQL. Para `ttl`, a configuração da aplicação é a escolha mais limpa.
