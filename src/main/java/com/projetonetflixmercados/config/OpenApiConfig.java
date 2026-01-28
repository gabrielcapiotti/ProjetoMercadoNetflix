package com.projetonetflixmercados.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração OpenAPI/Swagger para documentação da API.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Define as informações e configurações da API.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Netflix Mercados API")
                        .version("1.0.0")
                        .description("API RESTful de catálogo de mercados com geolocalização")
                        .contact(new Contact()
                                .name("Netflix Mercados Team")
                                .email("projeto.netflix.mercados@gmail.com")
                                .url("https://github.com/seu-usuario/projeto-netflix-mercados"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new SecurityRequirement()
                        .addList("Bearer JWT"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("Bearer JWT",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token de autenticação")));
    }

}
