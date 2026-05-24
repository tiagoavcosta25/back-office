# Entities JPA: bases

Este documento serve como referência para criar entities no backend Spring Boot deste projeto.

As entities devem ficar dentro do package do respetivo domínio:

```txt
backend/src/main/java/com/costat/backoffice/user/User.java
backend/src/main/java/com/costat/backoffice/product/Product.java
backend/src/main/java/com/costat/backoffice/order/Order.java
```

Cada ficheiro deve declarar o package correspondente:

```java
package com.costat.backoffice.user;
```

## Estrutura base

Uma entity JPA normalmente precisa de:

- `@Entity`: indica que a classe é uma tabela persistida.
- `@Table`: define o nome da tabela na base de dados.
- `@Id`: identifica a primary key.
- `@Column`: configura o mapeamento de cada coluna.
- Construtor `protected` sem argumentos: exigido pelo JPA.
- Getters: usados pela aplicação e pelo JPA.

Exemplo mínimo:

```java
package com.costat.backoffice.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    protected User() {
    }

    public UUID getId() {
        return id;
    }
}
```

## Exemplo: User

Schema atual:

```sql
CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY,
  user_type user_type NOT NULL,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  phone_number VARCHAR(20) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);
```

Entity correspondente:

```java
package com.costat.backoffice.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "user_type", nullable = false, columnDefinition = "user_type")
    private UserType userType;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "phone_number", nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected User() {
    }

    public User(
            UserType userType,
            String name,
            String email,
            String phoneNumber,
            String passwordHash
    ) {
        this.userType = userType;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UserType getUserType() {
        return userType;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
```

Enum correspondente:

```java
package com.costat.backoffice.user;

public enum UserType {
    ADMIN,
    CLIENT
}
```

## Regras de mapeamento

### Nomes

Na base de dados usa-se `snake_case`:

```sql
phone_number
password_hash
created_at
```

No Java usa-se `camelCase`:

```java
private String phoneNumber;
private String passwordHash;
private LocalDateTime createdAt;
```

O `@Column(name = "...")` liga os dois mundos:

```java
@Column(name = "phone_number", nullable = false, length = 20)
private String phoneNumber;
```

### UUID

Colunas `UUID` no Postgres devem ser mapeadas como:

```java
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import java.util.UUID;

@Id
@GeneratedValue(strategy = GenerationType.UUID)
@Column(name = "id", nullable = false)
private UUID id;
```

Isto faz com que o Hibernate gere o UUID ao persistir a entity. Como o schema atual não define `DEFAULT gen_random_uuid()` na base de dados, esta é a opção mais simples.

Alternativa: gerar o UUID manualmente no construtor:

```java
private UUID id = UUID.randomUUID();
```

Não mistures as duas abordagens na mesma entity.

### Timestamps

Colunas `TIMESTAMP` devem ser mapeadas como:

```java
import java.time.LocalDateTime;

@Column(name = "created_at", nullable = false)
private LocalDateTime createdAt;
```

Para preencher `created_at` e `updated_at` automaticamente dentro da entity, usa callbacks JPA como `@PrePersist` e `@PreUpdate`. A secção [Callbacks do ciclo de vida](lifecycle-callbacks.md) explica esses callbacks em detalhe.

### Valores monetários

Colunas `NUMERIC(10, 2)` ou `DECIMAL(10, 2)` devem usar `BigDecimal`, não `double`:

```java
import java.math.BigDecimal;

@Column(name = "price", nullable = false, precision = 10, scale = 2)
private BigDecimal price;
```

### Enums PostgreSQL

O schema atual usa enums nativos do Postgres:

```sql
CREATE TYPE user_type AS ENUM ('ADMIN', 'CLIENT');
```

Por isso, além de `@Enumerated(EnumType.STRING)`, a entity deve indicar o tipo PostgreSQL:

```java
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

@Enumerated(EnumType.STRING)
@JdbcType(PostgreSQLEnumJdbcType.class)
@Column(name = "user_type", nullable = false, columnDefinition = "user_type")
private UserType userType;
```

Para outros enums, muda o `columnDefinition`:

```java
@Column(name = "state", nullable = false, columnDefinition = "order_state")
private OrderState state;
```

```java
@Column(name = "state", nullable = false, columnDefinition = "license_state")
private LicenseState state;
```

## Validação

Para validar campos por tipo, consulta [Annotations de validação](../spring-boot/validation-annotations.md).

Regra prática:

- `@NotNull` para campos obrigatórios como `UUID`, enums e números referenciais;
- `@NotBlank` e `@Size` para `String`;
- `@Min`, `@Max`, `@Positive` e `@PositiveOrZero` para inteiros;
- `@DecimalMin`, `@DecimalMax` e `@Digits` para `BigDecimal`;
- `@Past`, `@Future`, `@PastOrPresent` e `@FutureOrPresent` para datas.

## Repository

O repository deve ser uma interface, não uma classe:

```java
package com.costat.backoffice.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);
}
```
