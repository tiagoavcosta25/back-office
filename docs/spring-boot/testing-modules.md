# Testes de Modulos

Estrutura recomendada:

```txt
backend/src/test/java/com/costat/backoffice/
  user/
    UserServiceTest.java
    UserControllerTest.java
```

Testes uteis para `UserService`:

- cria utilizador quando email e telefone nao existem;
- falha quando email ja existe;
- falha quando telefone ja existe;
- atualiza nome/email/telefone;
- falha quando tenta atualizar para email de outro utilizador.

Testes uteis para `UserController`:

- `POST /users` devolve `201`;
- request invalido devolve `400`;
- email duplicado devolve `409`;
- user inexistente devolve `404`.
