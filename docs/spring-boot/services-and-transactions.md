# Services e Transacoes

Services devem conter regras de negocio e orquestrar repositories ou outros services.

## UserService

Ficheiro:

```txt
backend/src/main/java/com/costat/backoffice/user/UserService.java
```

```java
package com.costat.backoffice.user;

import com.costat.backoffice.common.exceptions.DuplicateResourceException;
import com.costat.backoffice.common.exceptions.ResourceNotFoundException;
import com.costat.backoffice.user.dto.CreateUserRequest;
import com.costat.backoffice.user.dto.UpdateUserRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordHasher passwordHasher;

    public UserService(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public User createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }

        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException("Phone number already exists");
        }

        String passwordHash = passwordHasher.hash(request.password());

        User user = new User(
                request.userType(),
                request.name(),
                request.email(),
                request.phoneNumber(),
                passwordHash
        );

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public User updateUser(UUID id, UpdateUserRequest request) {
        User user = getById(id);

        userRepository.findByEmail(request.email())
                .filter(existingUser -> !existingUser.getId().equals(id))
                .ifPresent(existingUser -> {
                    throw new DuplicateResourceException("Email already exists");
                });

        if (!user.getPhoneNumber().equals(request.phoneNumber())
                && userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException("Phone number already exists");
        }

        user.changeProfile(request.name(), request.phoneNumber());
        user.changeEmail(request.email());

        return user;
    }

    @Transactional
    public void deleteUser(UUID id) {
        User user = getById(id);
        userRepository.delete(user);
    }
}
```

Notas importantes:

- `@Transactional` deve ficar normalmente no service.
- O service pode devolver entities para o controller mapear, ou pode devolver DTOs diretamente. Para manter responsabilidades claras, este exemplo deixa o controller fazer o mapping da response.

## Entity Managed e Dirty Checking

Quando carregas uma entity atraves de um repository dentro de uma transacao, essa entity fica em estado `managed`.

Exemplo:

```java
@Transactional
public User updateUser(UUID id, UpdateUserRequest request) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    user.changeProfile(request.name(), request.phoneNumber());
    user.changeEmail(request.email());

    return user;
}
```

Neste exemplo, `user` e uma entity `managed`.

Isto significa que:

- o Hibernate conhece esse objeto;
- o Hibernate guarda um snapshot do estado original;
- quando mudas campos desse objeto, o Hibernate consegue detetar as diferencas;
- no fim da transacao, o Hibernate faz `flush` (sincroniza as alteracoes pendentes em memoria com a base de dados);
- se houver alteracoes, ele envia o `UPDATE` necessario para a base de dados.

Este mecanismo chama-se `dirty checking`.

Por isso, neste caso nao e obrigatorio chamar:

```java
userRepository.save(user);
```

O update acontece porque a entity esta `managed`, nao porque chamaste `save`.

### Regra pratica

Usa `save` quando estas a criar uma entity nova:

```java
@Transactional
public User createUser(CreateUserRequest request) {
    User user = new User(
            request.userType(),
            request.name(),
            request.email(),
            request.phoneNumber(),
            passwordHasher.hash(request.password())
    );

    return userRepository.save(user);
}
```

Para updates, prefere carregar a entity, chamar metodos de dominio e devolver a entity:

```java
@Transactional
public User updateUser(UUID id, UpdateUserRequest request) {
    User user = getById(id);

    user.changeProfile(request.name(), request.phoneNumber());
    user.changeEmail(request.email());

    return user;
}
```

Este formato deixa claro que estas a alterar uma entity existente.

Tambem evita passar a ideia errada de que `save` e sempre necessario para fazer update em JPA.

### Posso chamar save no update?

Podes.

Isto tambem funciona:

```java
@Transactional
public User updateUser(UUID id, UpdateUserRequest request) {
    User user = getById(id);

    user.changeProfile(request.name(), request.phoneNumber());
    user.changeEmail(request.email());

    return userRepository.save(user);
}
```

Mas, se `user` foi carregado dentro da mesma transacao, normalmente e redundante.

O problema principal nao e tecnico. O problema e de leitura: pode dar a entender que JPA so grava alteracoes se chamares `save`, e isso nao e verdade para entities `managed`.

### Quando a entity nao esta managed

Uma entity pode estar `detached`, ou seja, fora do contexto de persistencia atual.

Exemplo tipico:

```java
User user = userRepository.findById(id).orElseThrow();
```

Se esta chamada aconteceu numa transacao que ja terminou, esse objeto deixa de estar `managed`.

Mais tarde, noutro sitio:

```java
user.changeEmail("new@email.com");
```

Essa alteracao, so por si, nao e automaticamente gravada. O Hibernate ja nao esta a acompanhar esse objeto.

Nestes casos, `save` pode voltar a associar a entity ao contexto de persistencia, mas em services normais e preferivel evitar esse fluxo. O padrao mais claro e:

```txt
abrir transacao
  -> carregar entity
  -> alterar entity
  -> terminar transacao
```

Ou seja, para este projeto:

- cria novo objeto: usa `save`;
- atualiza objeto existente: carrega dentro de `@Transactional`, altera, e nao precisas de `save`;
- evita receber entities JPA vindas de fora do service para depois tentar gravar.
