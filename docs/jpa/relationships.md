# Relações entre entities

Quando uma tabela tem foreign key, usa-se `@ManyToOne`, `@OneToOne` ou outra relação JPA.

Exemplo com `orders.user_id -> users.id`:

```java
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private User user;
```

Exemplo com `licenses.order_id -> orders.id`, onde cada licença pertence a uma única encomenda:

```java
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

@OneToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "order_id", nullable = false, unique = true)
private Order order;
```

Usa `fetch = FetchType.LAZY` por defeito em relações. Isto evita carregar objetos relacionados sem necessidade.

Nota: `@ManyToOne(fetch = FetchType.LAZY)` é a opção mais comum e previsível. `@OneToOne(fetch = FetchType.LAZY)` pode depender mais do provider/configuração do Hibernate, mas continua a comunicar bem a intenção de não carregar a relação sem necessidade.

## E o construtor?

Se a relação for obrigatória para a entity existir, o construtor público ou factory deve receber a entity relacionada:

```java
public Session(User user, int ttl) {
    this.user = user;
    this.ttl = ttl;
}
```

Se também expuseres a coluna FK como campo de leitura, o construtor continua a receber a entity, não o `userId`:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@Column(name = "user_id", insertable = false, updatable = false)
private UUID userId;

public Order(User user) {
    this.user = user;
}
```

Aqui o `userId` é só um espelho para leitura. Não deve ser passado no construtor, porque a source of truth continua a ser `user`.

Se a entity não mapear a relação e guardar apenas o id, então o construtor recebe o id:

```java
private UUID userId;

public AuditLog(UUID userId) {
    this.userId = userId;
}
```

Regra prática:

- relação mapeada com `User user`: o construtor recebe `user`;
- relação mapeada com `User user` e `UUID userId`: o construtor recebe `user`, e `userId` é só leitura;
- apenas `UUID userId` persistido: o construtor recebe `userId`.

## Coluna FK sem carregar a relação

Em alguns casos pode ser útil expor também o id da foreign key sem carregar a entity relacionada:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private User user;

@Column(name = "user_id", insertable = false, updatable = false)
private UUID userId;
```

Isto permite ler `order.getUserId()` sem forçar o carregamento de `user`.

Usa esta abordagem só quando for realmente útil para leitura ou DTOs. Não dupliques todas as foreign keys por hábito.
