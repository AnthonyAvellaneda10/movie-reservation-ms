package com.mitocode.ecommerce.gateway.filters;

import com.mitocode.ecommerce.gateway.execption.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Profile("cases")
@Order(-1)
public class AuthFilter implements GlobalFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final WebClient authClient;

    public AuthFilter() {
        this.authClient = WebClient.create("http://localhost:50000");
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (isExcluded(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("Auth → missing or malformed Authorization header on {}", path);
            return unauthorized(exchange);
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        return authClient
                .post()
                .uri("/api/v1/auth/validate/{token}", token)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response ->
                        Mono.error(new UnauthorizedException("Invalid token: " + token))
                )
                .bodyToMono(Void.class)
                .then(chain.filter(exchange))
                .onErrorResume(UnauthorizedException.class, ex -> {
                    log.warn("Auth → {}", ex.getMessage());
                    return unauthorized(exchange);
                });
    }

    private boolean isExcluded(String path) {
        return path.startsWith("/api/v1/auth/")
                || path.startsWith("/actuator/")
                || path.contains("/swagger-ui/")
                || path.contains("/api-docs");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }
}
