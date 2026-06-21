package com.mitocode.ecommerce.gateway.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@Profile("cases")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthSimulatorController {

    private static final Logger log = LoggerFactory.getLogger(AuthSimulatorController.class);

    private static final Set<String> VALID_TOKENS = Set.of("admin-token", "user-token", "test-token");

    @PostMapping("/validate/{token}")
    public ResponseEntity<Void> validate(@PathVariable String token) {
        if (VALID_TOKENS.contains(token)) {
            log.debug("Token válido: {}", token);
            return ResponseEntity.ok().build();
        }
        log.warn("Token inválido: {}", token);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

}
