package com.mitocode.ecommerce.gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Rutas programáticas con Java DSL (Case 6).
 *
 * Spring Cloud Gateway permite definir rutas de dos formas equivalentes:
 *   · YAML   → declarativo, legible, ideal para operaciones
 *   · Java   → programático, permite lógica condicional e inyección de dependencias
 *
 * Este bean define las rutas /demo/** como equivalente Java de las rutas YAML del módulo.
 * Compara la ruta "demo-products" con la ruta YAML "products" para ver que son idénticas
 * en comportamiento pero distintas en expresión.
 *
 * Rutas registradas:
 *   GET  /demo/products/**  → product-service  (con header X-Demo-Mode: true)
 *   POST /demo/payments/**  → payment-service   (con header X-Demo-Mode: true)
 *
 * El header X-Demo-Mode permite al servicio destino detectar que la request
 * proviene del gateway en modo demo y ajustar su comportamiento si lo necesita.
 */

@Configuration
@Profile("cases")
public class GatewayConfig {

    private static final Logger log = LoggerFactory.getLogger(GatewayConfig.class);

    @Bean
    public RouteLocator demoRoutes(RouteLocatorBuilder builder) {
        log.info("Registering programmatic demo routes (Java DSL)");

        return builder.routes()
                // Equivalente Java de la ruta YAML "products":
                //   - id: products
                //     uri: lb://product-service
                //     predicates:
                //       - Path=/api/v1/products/**
                //     filters:
                //       - AddRequestHeader=X-Demo-Mode, true
                .route("demo-products", r -> r
                        .path("/demo/products/**")
                        .filters(f -> f
                                .rewritePath("/demo/products/(?<segment>.*)", "/api/v1/products/${segment}")
                                .addRequestHeader("X-Demo-Mode", "true")
                        )
                        .uri("lb://product-service")
                )
                .build();
    }

}
