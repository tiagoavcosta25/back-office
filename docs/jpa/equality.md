# equals e hashCode

Não cries `equals` e `hashCode` com todos os campos da entity. Em JPA isso pode causar problemas com relações lazy, ciclos e alterações de estado.

Para começar, é aceitável não implementar `equals` e `hashCode`.

Se precisares mesmo, usa apenas o `id` e tem cuidado com entities ainda não persistidas:

```java
@Override
public boolean equals(Object other) {
    if (this == other) {
        return true;
    }
    if (!(other instanceof User user)) {
        return false;
    }
    return id != null && id.equals(user.id);
}

@Override
public int hashCode() {
    return getClass().hashCode();
}
```

