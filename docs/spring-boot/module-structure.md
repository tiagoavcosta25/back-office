# Estrutura de Modulos Spring Boot

Este documento descreve a organizacao base dos modulos de dominio do backend Spring Boot.

Para este projeto, faz mais sentido organizar por dominio:

```txt
backend/src/main/java/com/costat/backoffice/
  auth/
    SessionAuthFilter.java
    SessionCookieFactory.java

  session/
    Session.java
    SessionState.java
    SessionRepository.java
    SessionService.java
    SessionController.java
    SessionMapper.java
    dto/
      LoginRequest.java
      SessionResponse.java

  user/
    User.java
    UserType.java
    UserRepository.java
    UserService.java
    UserController.java
    UserMapper.java
    dto/
      CreateUserRequest.java
      UpdateUserRequest.java
      UserResponse.java

  common/
    ApiError.java
    PasswordHasher.java
    exceptions/
      BadCredentialsException.java
      InvalidSessionException.java
      ResourceNotFoundException.java
      DuplicateResourceException.java
      GlobalExceptionHandler.java
```

Isto significa que tudo o que pertence a `user` fica junto.
O mesmo principio aplica-se a `session`: a entity, repository, service, controller, mapper e DTOs ficam no modulo de sessao.

`auth/` e a excecao pequena para infraestrutura de autenticacao HTTP transversal. Um filtro que protege todos os endpoints ou uma factory que cria cookies de autenticacao nao pertencem apenas ao recurso `session`; pertencem ao mecanismo de auth da aplicacao.

Evita esta estrutura global para ja:

```txt
controller/
service/
repository/
model/
dto/
```

Essa estrutura parece arrumada no inicio, mas quando a app cresce espalha cada feature por muitos diretorios. Com modulos de dominio, abrir `user/` mostra quase tudo o que existe sobre utilizadores.

## Responsabilidades

Cada peca deve ter uma responsabilidade clara:

- `Controller`: recebe HTTP requests e devolve HTTP responses.
- `Service`: contem regras de negocio e orquestra repositories/outros services.
- `Model` ou `Entity`: representa dados persistidos e comportamento de dominio.
- `Repository`: comunica com a base de dados atraves do Spring Data JPA.
- `DTO`: define os dados que entram e saem da API.
- `Mapper`: converte entre entities e DTOs.
- `Exception`: representa erros de negocio ou de API.
- `GlobalExceptionHandler`: transforma exceptions em respostas HTTP consistentes.
- `Auth Filter`: valida requests protegidos antes de chegarem aos controllers.
- `Cookie Factory`: centraliza criacao, limpeza e leitura de cookies de autenticacao.

## Model vs Entity

Em muitos projetos Spring, a palavra `model` e usada de forma vaga. Pode significar:

- entity JPA;
- DTO de request/response;
- objeto de dominio sem persistencia;
- objeto usado na view, em apps com templates.

Neste projeto, usa esta regra:

- `User.java` e uma entity JPA.
- DTOs ficam dentro de `user/dto/`.
- Evita criar um package chamado `model` enquanto o projeto ainda e pequeno.

Ou seja, para este caso, `User` e o teu model de dominio persistido, mas no codigo chama-se simplesmente `User`.

## Fluxo de um Pedido

Exemplo: criar um utilizador.

```txt
POST /users
  -> UserController.createUser(request)
  -> UserService.createUser(...)
  -> UserRepository.existsByEmail(...)
  -> UserRepository.save(user)
  -> UserMapper.toResponse(user)
  -> HTTP 201 Created
```

O controller nao deve conter regras como "email ja existe" ou "como criar password hash". Isso pertence ao service.

## Estrutura Final

```txt
backend/src/main/java/com/costat/backoffice/
  BackOfficeApplication.java

  auth/
    SessionAuthFilter.java
    SessionCookieFactory.java

  session/
    Session.java
    SessionState.java
    SessionRepository.java
    SessionService.java
    SessionController.java
    SessionMapper.java
    dto/
      LoginRequest.java
      SessionResponse.java

  user/
    User.java
    UserType.java
    UserRepository.java
    UserService.java
    UserController.java
    UserMapper.java
    PasswordHasher.java
    dto/
      CreateUserRequest.java
      UpdateUserRequest.java
      ChangePasswordRequest.java
      UserResponse.java

  common/
    ApiError.java
    PasswordHasher.java
    exceptions/
      BadCredentialsException.java
      InvalidSessionException.java
      DuplicateResourceException.java
      ResourceNotFoundException.java
      GlobalExceptionHandler.java
```

Depois podes repetir a mesma ideia nos outros dominios:

```txt
product/
  Product.java
  ProductRepository.java
  ProductService.java
  ProductController.java
  ProductMapper.java
  dto/

order/
  Order.java
  OrderState.java
  OrderRepository.java
  OrderService.java
  OrderController.java
  OrderMapper.java
  dto/

license/
  License.java
  LicenseState.java
  LicenseRepository.java
  LicenseService.java
  LicenseController.java
  LicenseMapper.java
  dto/
```

## Regras Praticas

- Controllers devem ser pequenos.
- Services devem conter regras de negocio.
- Repositories nao devem conter regras de negocio.
- Entities devem proteger o proprio estado.
- DTOs devem ser contratos da API, nao copias cegas da tabela.
- Mappers devem evitar expor campos sensiveis.
- `passwordHash` nunca deve sair na response.
- `@Transactional` deve ficar preferencialmente no service.
- Nao cries packages globais por camada enquanto a app ainda e pequena.
- Coloca filtros e cookies de autenticacao em `auth/` quando protegem varios modulos.
- Mantem `session/` focado na sessao persistida e nas suas regras de negocio.
