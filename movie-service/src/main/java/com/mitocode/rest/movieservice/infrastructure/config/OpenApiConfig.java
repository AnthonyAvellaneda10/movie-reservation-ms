package com.mitocode.rest.movieservice.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI movieServiceOpenAPI() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("Movie Service API")
                                .description("""
                                Servicio de catálogo de películas y funciones del Sistema de Reserva de Cine.
                                
                                **Características clave:**
                                - Catálogo completo de películas (CRUD).
                                - Programación de funciones (screenings) por sala.
                                - Regla de negocio de decremento de asientos con invariante no negativo.
                                - Integración con patrón SAGA para compensar liberaciones.
                                """)
                                .version("1.0.0")
                                .contact(
                                        new Contact()
                                                .name("Cinema Support")
                                                .email("support@cinemareservation.com")
                                )
                )
                .addServersItem(new Server()
                        .url("http://localhost:51100/api/v1")
                        .description("Servidor local (Movie Service)"))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT RS256 - Obtener token válido del auth-service")));
    }
}
