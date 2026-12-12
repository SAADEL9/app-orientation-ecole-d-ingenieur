package com.micro.service.catalogservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Catalog service API",
                version = "v1",
                description = "Consultation du catalogue des écoles d'ingénieurs et des filières."
        )
)
public class OpenApiConfig {
}
