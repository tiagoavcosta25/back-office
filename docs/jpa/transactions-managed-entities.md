# Transações e entities managed

Entities representam dados e regras simples do domínio, mas não devem controlar transações.

As transações devem ficar nos services:

```java
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(User user) {
        return userRepository.save(user);
    }
}
```

Usa `@Transactional(readOnly = true)` para operações apenas de leitura.

Quando uma entity é carregada dentro de uma transação, fica `managed`: o Hibernate acompanha esse objeto e deteta alterações automaticamente.

Exemplo:

```java
@Transactional
public User updateUser(UUID id, String email) {
    User user = userRepository.findById(id)
            .orElseThrow();

    user.changeEmail(email);

    return user;
}
```

Neste caso, não é obrigatório chamar `userRepository.save(user)`. No fim da transação, o Hibernate faz `flush` (sincroniza as alterações pendentes em memória com a base de dados) e grava as alterações detetadas através de `dirty checking`.

Regra prática:

- para criar uma entity nova, usa `save`;
- para atualizar uma entity carregada dentro da transação, altera a entity e deixa o Hibernate fazer flush;
- evita receber entities JPA vindas de fora do service e tentar gravá-las depois, porque podem estar `detached`.

