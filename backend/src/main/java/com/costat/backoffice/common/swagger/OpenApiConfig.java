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
