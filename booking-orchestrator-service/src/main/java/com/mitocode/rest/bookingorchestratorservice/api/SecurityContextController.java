package com.mitocode.rest.bookingorchestratorservice.api;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoint de diagnóstico para mostrar qué extrae Spring Security del JWT.
 *
 * GET /security/me → SecurityContextResponse
 */
@RestController
@RequestMapping("/security")
public class SecurityContextController {

    @GetMapping("/me")
    public SecurityContextResponse me(@AuthenticationPrincipal Jwt jwt) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Lo que viene EN el token
        List<String> rolesInToken = jwt.getClaimAsStringList("roles");

        // Lo que Spring Security mapeó a GrantedAuthority
        List<String> authoritiesInSecurityContext = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .toList();

        return new SecurityContextResponse(
                jwt.getSubject(),
                rolesInToken != null ? rolesInToken : List.of(),
                authoritiesInSecurityContext,
                jwt.getClaims()
        );
    }

    public record SecurityContextResponse(
            String subject,
            List<String> rolesInToken,
            List<String> rolesInSecurityContext,
            Map<String, Object> allClaims
    ) {}
}
