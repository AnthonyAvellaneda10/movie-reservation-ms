package com.mitocode.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .authorizeHttpRequests(auth ->
                        auth.anyRequest().authenticated() // Requiere autenticación para cualquier solicitud.
                )
                .httpBasic(Customizer.withDefaults())  // Habilita autenticación HTTP Basic con configuración por defecto.
                // CSRF protege aplicaciones web con sesión/cookies.
                // Config Server es una API REST — cada petición lleva credenciales Basic,
                // no hay sesión ni cookies de sesión, por lo que CSRF no aplica.
                .csrf(AbstractHttpConfigurer::disable)
                .build();
    }
}
