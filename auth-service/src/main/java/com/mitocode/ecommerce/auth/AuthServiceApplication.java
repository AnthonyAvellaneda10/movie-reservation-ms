package com.mitocode.ecommerce.auth;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
@OpenAPIDefinition(
        info = @Info(title = "Auth Service API", version = "3.5.2", description = "Servicio de autenticación y autorización del e-commerce MitoCode"),
        tags = {
                @Tag(name = "Auth", description = "Endpoints de autenticación y autorización")
        },
        servers = {
                @Server(url = "http://localhost:50003", description = "Servidor local de desarrollo"),
                @Server(url = "http://localhost:50003", description = "Servidor local de desarrollo"),
                @Server(url = "http://localhost:50003", description = "Servidor local de desarrollo"),
        }
)*/
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}