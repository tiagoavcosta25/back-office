# DTOs, Mappers e Validacao

DTO significa Data Transfer Object.

As annotations de validação mais usadas neste projeto estão em [Annotations de validação](validation-annotations.md).

Usa DTOs para nao expor diretamente as entities na API. Isto permite:

- esconder campos sensiveis, como `passwordHash`;
- controlar o formato da API;
- mudar a base de dados sem partir imediatamente os contratos HTTP;
- validar input antes de chegar ao service.

## CreateUserRequest

Ficheiro:

```txt
backend/src/main/java/com/costat/backoffice/user/dto/CreateUserRequest.java
```

```java
package com.costat.backoffice.user.dto;

import com.costat.backoffice.user.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotNull
        UserType userType,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(max = 20)
        String phoneNumber,

        @NotBlank
        @Size(min = 8, max = 255)
        String password
) {
}
```

O request recebe `password`, nao `passwordHash`. O hash deve ser criado no backend.

Se usares `jakarta.validation`, garante que existe dependency de validation no `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

## UpdateUserRequest

Ficheiro:

```txt
backend/src/main/java/com/costat/backoffice/user/dto/UpdateUserRequest.java
```

```java
package com.costat.backoffice.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(max = 20)
        String phoneNumber
) {
}
```

Para updates parciais com `PATCH`, podes criar outro DTO onde os campos podem ser `null`. Para updates completos com `PUT`, faz sentido exigir todos os campos editaveis.

## UserResponse

Ficheiro:

```txt
backend/src/main/java/com/costat/backoffice/user/dto/UserResponse.java
```

```java
package com.costat.backoffice.user.dto;

import com.costat.backoffice.user.UserType;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        UserType userType,
        String name,
        String email,
        String phoneNumber,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
```

Nao inclui `passwordHash`.

## Mapper

Ficheiro:

```txt
backend/src/main/java/com/costat/backoffice/user/UserMapper.java
```

```java
package com.costat.backoffice.user;

import com.costat.backoffice.user.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUserType(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
```

Para este projeto, um mapper manual e suficiente.

Bibliotecas como MapStruct podem ser uteis mais tarde, mas no inicio adicionam configuracao e abstracao sem grande ganho.

## Onde Fica a Validacao

Validacao simples de formato deve ficar nos DTOs:

```java
@Email
String email
```

```java
@Size(max = 20)
String phoneNumber
```

Validacao de regra de negocio deve ficar no service:

```java
if (userRepository.existsByEmail(request.email())) {
    throw new DuplicateResourceException("Email already exists");
}
```

Validacao de consistencia interna pode ficar na entity:

```java
public void changeEmail(String email) {
    if (email == null || email.isBlank()) {
        throw new IllegalArgumentException("Email is required");
    }

    this.email = email;
}
```

Regra pratica:

- DTO valida forma do input.
- Service valida regras que precisam de base de dados ou outros modulos.
- Entity protege o seu proprio estado.

## DTOs Diferentes para Create, Update e Response

Nao uses o mesmo DTO para tudo.

Exemplo:

- `CreateUserRequest`: inclui password.
- `UpdateUserRequest`: nao inclui password se a password tiver endpoint proprio.
- `UserResponse`: nunca inclui password nem password hash.

Isto parece mais ficheiros, mas evita bugs e exposicao acidental de dados sensiveis.

## Endpoint Separado para Password

Mais tarde, a password deve ter um fluxo separado:

```txt
PUT /users/{id}/password
```

DTO:

```java
package com.costat.backoffice.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank
        String currentPassword,

        @NotBlank
        @Size(min = 8, max = 255)
        String newPassword
) {
}
```

Isto evita misturar alteracao de perfil com alteracao de credenciais.
