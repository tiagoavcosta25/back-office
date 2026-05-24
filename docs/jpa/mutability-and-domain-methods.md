# Mutabilidade e métodos de domínio

Mutabilidade é a capacidade de um objeto mudar depois de ser criado.

Entities JPA normalmente são mutáveis, porque o JPA precisa conseguir alterar o estado do objeto e sincronizar essas alterações com a base de dados.
A questão não é tornar tudo imutável. A questão é evitar que qualquer parte da aplicação consiga pôr a entity num estado inválido através de setters genéricos.

Evita este estilo:

```java
user.setEmail("new@example.com");
user.setUserType(UserType.ADMIN);
user.setPasswordHash("plain-text-password");
user.setCreatedAt(null);
```

O problema é que todos os campos ficam abertos a alteração direta, sem regras. Isto torna fácil criar bugs como:

- mudar `createdAt` por acidente;
- promover um `CLIENT` para `ADMIN` fora do fluxo correto;
- guardar uma password sem hash;
- mudar o estado de uma `Order` para `COMPLETED` sem gerar licença;
- alterar o preço de um `Product` sem criar registo em `products_price_history`.

Preferível:

- construtor público ou factory method para criar uma entity válida;
- getters para leitura;
- métodos de domínio para mudanças com significado.

Exemplo simples:

```java
public void changeEmail(String email) {
    this.email = email;
}
```

O método `changeEmail` comunica intenção. Não estás só a alterar um campo; estás a executar uma operação do domínio.

Exemplo mais útil:

```java
public void changeEmail(String email) {
    if (email == null || email.isBlank()) {
        throw new IllegalArgumentException("Email is required");
    }

    this.email = email;
}
```

## Exemplo com Product

Evita isto:

```java
product.setPrice(new BigDecimal("19.99"));
```

Preferível:

```java
public void changePrice(BigDecimal newPrice) {
    if (newPrice == null || newPrice.signum() < 0) {
        throw new IllegalArgumentException("Price must not be negative");
    }

    this.price = newPrice;
}
```

E no service podes coordenar a regra maior:

```java
@Transactional
public void changeProductPrice(UUID productId, BigDecimal newPrice, UUID updatedBy) {
    Product product = productRepository.findById(productId).orElseThrow();
    BigDecimal oldPrice = product.getPrice();

    product.changePrice(newPrice);
    priceHistoryService.recordPriceChange(product, oldPrice, newPrice, updatedBy);
}
```

Assim, a entity protege a regra local do preço, e o service garante a regra transversal de guardar histórico.

## Exemplo com Order

Evita isto:

```java
order.setState(OrderState.COMPLETED);
```

Preferível:

```java
public void complete() {
    if (state != OrderState.CREATED) {
        throw new IllegalStateException("Only created orders can be completed");
    }

    state = OrderState.COMPLETED;
}

public void cancel() {
    if (state == OrderState.COMPLETED) {
        throw new IllegalStateException("Completed orders cannot be canceled");
    }

    state = OrderState.CANCELED;
}
```

Isto impede transições inválidas como `REFUNDED -> COMPLETED` ou `COMPLETED -> CANCELED`, dependendo das regras que definires.

## Exemplo com License

Evita isto:

```java
license.setState(LicenseState.DISABLED);
```

Preferível:

```java
public void disable() {
    if (state == LicenseState.DISABLED) {
        return;
    }

    state = LicenseState.DISABLED;
}

public void activate() {
    if (state == LicenseState.ACTIVE) {
        return;
    }

    state = LicenseState.ACTIVE;
}
```

Mesmo que a lógica seja pequena, o nome do método documenta a operação.

## E o JPA precisa de setters?

Não necessariamente.

Com annotations nos campos, o JPA usa field access:

```java
@Id
private UUID id;
```

Nesse modo, o JPA consegue preencher os campos diretamente por reflexão. Precisas do construtor `protected` sem argumentos, mas não precisas de setters públicos para tudo.

```java
protected User() {
}
```

## Quando setters são aceitáveis?

Setters podem ser aceitáveis em casos simples e controlados, mas evita gerar setters automaticamente para todos os campos.

Aceitável:

```java
private void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
}
```

Ou package-private quando só classes do mesmo package devem usar:

```java
void markPasswordChanged(String passwordHash) {
    this.passwordHash = passwordHash;
}
```

Regra prática para este projeto:

- campos técnicos como `id`, `createdAt`, `updatedAt`: sem setters públicos;
- estado de domínio como `OrderState` e `LicenseState`: mudar por métodos como `complete()`, `cancel()`, `disable()`;
- campos editáveis simples como `name` ou `description`: métodos explícitos como `rename()` ou `changeDescription()`;
- alterações que envolvem várias tabelas, como preço + histórico: coordenar no service.

Isto mantém a entity menos propensa a estados inválidos do que um conjunto livre de setters.

