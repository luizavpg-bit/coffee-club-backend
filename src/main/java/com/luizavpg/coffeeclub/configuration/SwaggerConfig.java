
package com.luizavpg.coffeeclub.configuration;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI coffeeClubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Clube Pausa Obrigatória")
                        .description("API do clube de assinatura de cafés e chás.")
                        .version("v1.0.0")
                        .license(new License()
                                .name("Projeto pessoal")
                                .url("https://github.com/luizavpg-bit/coffee-club-backend"))
                        .contact(new Contact()
                                .name("Luiza")
                                .url("https://github.com/luizavpg-bit")))
                .externalDocs(new ExternalDocumentation()
                        .description("Repositório GitHub")
                        .url("https://github.com/luizavpg-bit/coffee-club-backend"))
                .components(new Components()
                        .addSecuritySchemes("jwt_auth", createSecurityScheme()))
                .addSecurityItem(new SecurityRequirement().addList("jwt_auth"));
    }

    @Bean
    OpenApiCustomizer customerGlobalHeaderOpenApiCustomiser() {
        return openApi -> openApi.getPaths().values()
                .forEach(pathItem -> pathItem.readOperations().forEach(operation -> {

                    ApiResponses apiResponses = operation.getResponses();

                    apiResponses.addApiResponse("200", createApiResponse("Sucesso!"));
                    apiResponses.addApiResponse("201", createApiResponse("Objeto criado!"));
                    apiResponses.addApiResponse("204", createApiResponse("Objeto excluído!"));
                    apiResponses.addApiResponse("400", createApiResponse("Erro na requisição!"));
                    apiResponses.addApiResponse("401", createApiResponse("Não autenticado!"));
                    apiResponses.addApiResponse("403", createApiResponse("Acesso proibido!"));
                    apiResponses.addApiResponse("404", createApiResponse("Objeto não encontrado!"));
                    apiResponses.addApiResponse("500", createApiResponse("Erro interno da aplicação!"));

                }));
    }

    private ApiResponse createApiResponse(String message) {
        return new ApiResponse().description(message);
    }

    private SecurityScheme createSecurityScheme() {
        return new SecurityScheme()
                .name("jwt_auth")
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Insira o token JWT.");
    }
}
