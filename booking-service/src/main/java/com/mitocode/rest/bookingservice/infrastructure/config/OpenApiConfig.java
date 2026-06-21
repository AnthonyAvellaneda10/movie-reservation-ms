package com.mitocode.rest.bookingservice.infrastructure.config;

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
    public OpenAPI bookingServiceOpenAPI() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("Booking Service API")
                                .description("""
                                Servicio de reservas del Sistema de Reserva de Cine.
                                
                                **Características clave:**
                                - Creación de reservas mediante orquestación SAGA.
                                - Gestión de estados de reserva (PENDING, CONFIRMED, CANCELLED).
                                - Consulta de reservas por ID.
                                - Cancelación de reservas con flujo SAGA de compensación.
                                """)
                                .version("1.0.0")
                                .contact(
                                        new Contact()
                                                .name("Cinema Support")
                                                .email("support@cinemareservation.com")
                                )
                )
                .addServersItem(new Server()
                        .url("http://localhost:51200/api/v1")
                        .description("Servidor local (Booking Service)"))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT RS256 - Obtener token válido del auth-service")));
    }
}
