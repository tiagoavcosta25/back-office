# Mapeamento avancado

## @Embedded e @Embeddable

Permitem agrupar campos que pertencem à mesma tabela, mas fazem sentido como objeto de valor em Java.

Exemplo:

```java
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class Money {

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    protected Money() {
    }
}
```

Isto pode ser interessante mais tarde para `price` + `currency`, mas para já manter os campos diretos na entity é mais simples. No teu schema atual, como a coluna se chama `price` e o campo do value object se chama `amount`, precisarias de `@AttributeOverride`, explicado na secção seguinte.

Exemplo real neste projeto: `products`, `orders` e talvez histórico de preços têm sempre valor + moeda. Um `Money` podia evitar espalhar `price` e `currency` como campos soltos em várias entities.

Sem `@Embedded`:

```java
@Column(name = "price", nullable = false, precision = 10, scale = 2)
private BigDecimal price;

@Column(name = "currency", nullable = false, length = 3)
private String currency;
```

Com `@Embedded`, o conceito fica agrupado:

```java
import jakarta.persistence.Embedded;

@Embedded
private Money money;
```

Para já, eu só introduziria isto quando sentires duplicação real ou regras próprias, como validar moeda, impedir valores negativos ou formatar valores de forma consistente.

## @AttributeOverride

Permite mudar o nome das colunas usadas por um `@Embedded`.

Isto é útil quando reutilizas o mesmo value object em contextos diferentes.

Exemplo: se tiveres um `Money` embutido em `Product`, podes querer mapear para `price` e `currency`:

```java
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;

@Embedded
@AttributeOverrides({
        @AttributeOverride(
                name = "amount",
                column = @Column(name = "price", nullable = false, precision = 10, scale = 2)
        ),
        @AttributeOverride(
                name = "currency",
                column = @Column(name = "currency", nullable = false, length = 3)
        )
})
private Money money;
```

O `Money` pode chamar o campo `amount`, mas a tabela continua a chamar a coluna `price`.

## @MappedSuperclass

Permite criar uma classe base com campos comuns, sem criar uma tabela própria para essa classe.

Exemplo real neste projeto: várias tabelas têm `id`, `created_at` e `updated_at`. Se decidires uniformizar esses campos com a mesma nullability e comportamento, poderias criar:

```java
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;
import java.util.UUID;

@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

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
}
```

Depois:

```java
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;
}
```

Não começaria obrigatoriamente com isto já. É útil quando vires repetição real em várias entities e quando as tabelas partilharem mesmo os mesmos campos.

## @Convert e AttributeConverter

Permitem converter entre um tipo Java e o valor guardado na base de dados.

Exemplo real neste projeto: em vez de representar `currency` como `String`, poderias criar um tipo `CurrencyCode`.

```java
public record CurrencyCode(String value) {

    public CurrencyCode {
        if (value == null || value.length() != 3) {
            throw new IllegalArgumentException("Currency must have 3 characters");
        }
    }
}
```

Converter:

```java
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class CurrencyCodeConverter implements AttributeConverter<CurrencyCode, String> {

    @Override
    public String convertToDatabaseColumn(CurrencyCode currencyCode) {
        return currencyCode == null ? null : currencyCode.value();
    }

    @Override
    public CurrencyCode convertToEntityAttribute(String value) {
        return value == null ? null : new CurrencyCode(value);
    }
}
```

Uso:

```java
import jakarta.persistence.Convert;

@Convert(converter = CurrencyCodeConverter.class)
@Column(name = "currency", nullable = false, length = 3)
private CurrencyCode currency;
```

Para já, `String currency` é suficiente. `@Convert` começa a valer a pena quando queres regras fortes no tipo Java.

## @Access

Controla como o JPA lê e escreve os valores da entity:

- diretamente nos campos;
- através dos getters/setters.

Quando o Hibernate carrega uma linha da base de dados, ele precisa preencher o objeto Java. Quando grava alterações, precisa ler os valores do objeto Java. `@Access` controla esse mecanismo.

Normalmente não precisas escrever `@Access`, porque o JPA decide pelo sítio onde colocas o `@Id`.

### Field access

Se o `@Id` está no campo, JPA usa field access:

```java
@Entity
public class User {

    @Id
    private UUID id;

    @Column(name = "email", nullable = false)
    private String email;

    public String getEmail() {
        return email;
    }
}
```

Neste modo, o JPA lê e escreve diretamente os campos privados por reflexão.

Ou seja, ao carregar da DB:

```txt
users.email -> campo private email
```

O JPA não precisa chamar:

```java
setEmail(...)
```

Por isso consegues ter entities sem setters públicos.

### Property access

Se o `@Id` está no getter, JPA usa property access:

```java
@Entity
public class User {

    private UUID id;
    private String email;

    @Id
    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
```

Neste modo, o JPA trabalha através dos métodos. Isto tende a exigir setters para preencher a entity.

Regra:

```txt
@Id no campo  -> field access
@Id no getter -> property access
```

Podes forçar explicitamente:

```java
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;

@Access(AccessType.FIELD)
@Entity
public class User {
}
```

Mas neste projeto, não precisas de `@Access` se fores consistente.

Regra prática para este projeto:

```txt
Usa field access.
Põe annotations nos campos.
Não ponhas annotations nos getters.
Não mistures os dois estilos na mesma entity.
```

Preferível:

```java
@Id
@Column(name = "id", nullable = false)
private UUID id;

@Column(name = "email", nullable = false)
private String email;
```

Evita:

```java
@Column(name = "email", nullable = false)
public String getEmail() {
    return email;
}
```

Field access é mais simples e combina melhor com a abordagem deste guia: getters para leitura, métodos de domínio para alterações e sem setters públicos para tudo.

## @CreationTimestamp e @UpdateTimestamp

São annotations do Hibernate, não JPA puro. Fazem algo parecido com `@PrePersist` e `@PreUpdate`.

```java
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@CreationTimestamp
@Column(name = "created_at", nullable = false, updatable = false)
private LocalDateTime createdAt;

@UpdateTimestamp
@Column(name = "updated_at", nullable = false)
private LocalDateTime updatedAt;
```

São práticas, mas prendem mais a entity ao Hibernate. Como este projeto já usa Hibernate por baixo do Spring Data JPA, é uma opção aceitável. Se quiseres ficar mais próximo de JPA puro, usa `@PrePersist` e `@PreUpdate`.

