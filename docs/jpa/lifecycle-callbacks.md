# Callbacks do ciclo de vida

JPA permite executar métodos automaticamente em certos momentos da vida de uma entity. Estes métodos são chamados callbacks.

São úteis para lógica pequena e local à própria entity, como preencher timestamps, normalizar campos simples ou calcular valores internos.

## @PrePersist

Executa antes da entity ser inserida pela primeira vez na base de dados.

Uso típico:

- preencher `createdAt`;
- preencher `updatedAt`;
- garantir valores iniciais antes do `INSERT`.

Exemplo:

```java
@PrePersist
void onCreate() {
    LocalDateTime now = LocalDateTime.now();
    createdAt = now;
    updatedAt = now;
}
```

Exemplo real neste projeto: quando crias um `Product`, não queres obrigar todos os services/controllers a lembrar-se de preencher `createdAt` e `updatedAt`.

```java
@Entity
@Table(name = "products")
public class Product {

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
}
```

Quando chamas:

```java
productRepository.save(product);
```

Se o `product` ainda não existe na base de dados, o JPA chama `onCreate()` antes do `INSERT`.

## @PreUpdate

Executa antes de uma entity já existente ser atualizada na base de dados.

Uso típico:

- atualizar `updatedAt`;
- recalcular campos derivados antes do `UPDATE`.

Exemplo:

```java
@PreUpdate
void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```

Exemplo real neste projeto: quando alteras o preço de um `Product`, a coluna `updated_at` deve mudar automaticamente.

```java
public void changePrice(BigDecimal newPrice) {
    this.price = newPrice;
}

@PreUpdate
void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```

Se alterares uma entity dentro de uma transação:

```java
user.changeEmail("new@example.com");
```

Quando o JPA fizer flush das alterações (sincronizar as alterações pendentes em memória com a base de dados), chama `onUpdate()` antes do `UPDATE`.

## @PostLoad

Executa depois da entity ser carregada da base de dados.

Pode ser útil para preparar campos temporários que não existem na tabela. Exemplo neste projeto: a licença é guardada como `UUID`, mas queres mostrar uma versão curta numa listagem.

```java
import jakarta.persistence.PostLoad;
import jakarta.persistence.Transient;

import java.util.UUID;

@Column(name = "license_key", nullable = false, unique = true)
private UUID licenseKey;

@Transient
private String shortLicenseKey;

@PostLoad
void onLoad() {
    String value = licenseKey.toString();
    shortLicenseKey = value.substring(0, 8);
}

public String getShortLicenseKey() {
    return shortLicenseKey;
}
```

Assim a tabela guarda a chave completa, mas a aplicação pode mostrar algo como `a3f91c20` numa listagem.

Nota: para valores simples, muitas vezes é melhor criar só um getter calculado e nem usar `@PostLoad`:

```java
public String getShortLicenseKey() {
    return licenseKey.toString().substring(0, 8);
}
```

Usa `@PostLoad` quando queres preparar/cachear um valor temporário assim que a entity é carregada. Para cálculos simples, um getter é mais claro.

## @PreRemove

Executa antes da entity ser removida da base de dados.

Exemplo:

```java
@PreRemove
void beforeDelete() {
    updatedAt = LocalDateTime.now();
}
```

Usa com cuidado. Se o objetivo for manter histórico, normalmente é melhor usar soft delete ou uma tabela de histórico em vez de depender só deste callback.

Exemplo real neste projeto: se algum dia permitires apagar produtos, talvez queiras impedir apagamento físico quando já existem orders. Esse tipo de regra deve ficar no `ProductService`, não no `@PreRemove`, porque precisa consultar outras tabelas.

```java
@Transactional
public void deleteProduct(UUID productId) {
    boolean hasOrders = orderRepository.existsByProductId(productId);

    if (hasOrders) {
        throw new IllegalStateException("Cannot delete product with orders");
    }

    productRepository.deleteById(productId);
}
```

Ou seja: `@PreRemove` existe, mas para este projeto provavelmente não é a primeira opção.

## @PostPersist, @PostUpdate e @PostRemove

Executam depois da operação correspondente:

- `@PostPersist`: depois do `INSERT`;
- `@PostUpdate`: depois do `UPDATE`;
- `@PostRemove`: depois do `DELETE`.

Exemplo:

```java
@PostPersist
void afterCreate() {
    // A entity já foi inserida.
}
```

Exemplo real onde pode parecer útil: depois de criar uma `Order`, enviar email ou gerar licença.

Não faças isso dentro da entity:

```java
@PostPersist
void afterCreate() {
    // Evitar: enviar email, chamar services, criar licença, publicar eventos externos.
}
```

Melhor no service:

```java
@Transactional
public Order completeOrder(UUID orderId) {
    Order order = orderRepository.findById(orderId).orElseThrow();
    order.complete();
    licenseService.createForOrder(order);
    return order;
}
```

No geral, evita pôr lógica de negócio pesada nestes métodos. Não faças chamadas HTTP, envio de emails, chamadas a outros services ou queries a repositories dentro de callbacks da entity.

Para efeitos secundários mais complexos, usa services ou eventos da aplicação.

## Resumo dos callbacks

```txt
@PrePersist   -> antes do INSERT
@PostPersist  -> depois do INSERT
@PreUpdate    -> antes do UPDATE
@PostUpdate   -> depois do UPDATE
@PreRemove    -> antes do DELETE
@PostRemove   -> depois do DELETE
@PostLoad     -> depois do SELECT/carregamento da entity
```

Para este projeto, os mais úteis agora são `@PrePersist` e `@PreUpdate` para `created_at` e `updated_at`.

