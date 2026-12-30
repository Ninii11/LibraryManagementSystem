package com.example.library.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String BASIC_AUTH = "basicAuth";

    @Bean
    public OpenAPI libraryOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Library REST API")
                        .version("1.0")
                        .description("GET endpoints are public; POST, PUT and DELETE "
                                + "require HTTP Basic authentication."))
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH))
                .components(new Components().addSecuritySchemes(BASIC_AUTH,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")));
    }

    // Adds an Accept-Language selector (ka / en) to every operation in Swagger UI
    @Bean
    public OperationCustomizer acceptLanguageHeader() {
        return (operation, handlerMethod) -> {
            HeaderParameter language = new HeaderParameter();
            language.setName("Accept-Language");
            language.setDescription("Response language: ka (Georgian, default) or en (English)");
            language.setRequired(false);
            language.setSchema(new StringSchema()._enum(List.of("ka", "en"))._default("ka"));
            operation.addParametersItem(language);
            return operation;
        };
    }
}
