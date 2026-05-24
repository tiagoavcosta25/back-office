# Swagger / OpenAPI

O backend tem Swagger UI atraves de `springdoc-openapi`.

Depois de correr o backend:

```sh
cd backend
mvn spring-boot:run
```

abre:

```txt
http://localhost:8080/api/swagger-ui.html
```

O documento OpenAPI em JSON fica disponivel em:

```txt
http://localhost:8080/api/v3/api-docs
```

Por defeito, o Spring Boot corre na porta `8080`, porque nao existe `server.port` definido em `backend/src/main/resources/application.properties`.

Todas as rotas HTTP ficam debaixo de `/api`, definido por:

```properties
server.servlet.context-path=/api
```

Se a porta `8080` estiver ocupada, define outra porta em `backend/src/main/resources/application.properties`:

```properties
server.port=8081
```

Nesse caso, os URLs passam a ser:

```txt
http://localhost:8081/api/swagger-ui.html
http://localhost:8081/api/v3/api-docs
```

## Dependency Maven

O `backend/pom.xml` inclui o starter da UI OpenAPI:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.3</version>
</dependency>
```

## Configuracao OpenAPI

A configuracao fica em:

```txt
backend/src/main/java/com/costat/backoffice/common/swagger/OpenApiConfig.java
```

```java
package com.costat.backoffice.common.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI backOfficeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Back Office API")
                        .version("v1")
                        .description("API for the back-office application"));
    }
}
```
