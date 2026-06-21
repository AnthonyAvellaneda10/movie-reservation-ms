package com.mitocode.ecommerce.auth.config.github;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mitocode.ecommerce.auth.api.dto.TokenResponse;
import com.mitocode.ecommerce.auth.application.JwtTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * Configura el login con GitHub vía OAuth2 Authorization Code.
 * <p>
 * Solo activo con: -Dspring.profiles.active=github
 * <p>
 * ── Flujo completo ────────────────────────────────────────────────────────────
 * <p>
 * 1. Cliente llama:  GET /api/v1/auth/login/oauth2/github
 * 2. auth-service → 302 redirect a /oauth2/authorization/github
 * 3. Spring OAuth2 → 302 redirect a https://github.com/login/oauth/authorize
 * con: client_id, scope, state (CSRF), redirect_uri
 * 4. Usuario autoriza la app en GitHub
 * 5. GitHub → 302 redirect a http://localhost:50003/login/oauth2/code/github
 * con: code, state
 * 6. Spring intercambia code → GitHub access_token
 * 7. Spring consulta api.github.com/user con el access_token → OAuth2User
 * 8. GitHubSuccessHandler genera nuestro JWT (RS256) con datos del usuario
 * 9. Responde con TokenResponse JSON (mismo formato que POST /auth/login)
 * <p>
 * ── Por qué dos SecurityFilterChain ──────────────────────────────────────────
 * <p>
 * SecurityConfig (default order) maneja todos los requests con SessionCreationPolicy.STATELESS.
 * El flujo OAuth2 necesita sesión para el parámetro "state" (protección CSRF entre
 * el step 3 y el step 5 — GitHub verifica que el state enviado == state recibido).
 *
 * @Order(1) + securityMatcher("/oauth2/**", "/login/**") → este filter chain
 * intercepta los paths del flujo OAuth2 ANTES que SecurityConfig.
 * Para todos los demás paths (/api/v1/auth/**), SecurityConfig sigue siendo STATELESS.
 * <p>
 * ── Registro en GitHub OAuth App ─────────────────────────────────────────────
 * <p>
 * https://github.com/settings/developers → OAuth Apps → New OAuth App
 * Application name:        Spring Boot Cloud (dev)
 * Homepage URL:            http://localhost:50003
 * Authorization callback URL: http://localhost:50003/login/oauth2/code/github
 * <p>
 * ── Variables de entorno requeridas ──────────────────────────────────────────
 * <p>
 * GITHUB_CLIENT_ID=<tu-client-id>
 * GITHUB_CLIENT_SECRET=<tu-client-secret>
 * O configurar en application-github.yml
 */
@Configuration
@Profile("github")
public class GitHubOAuth2Config {

    private final ObjectMapper objectMapper;
    private final JwtTokenService jwtTokenService;

    public GitHubOAuth2Config(ObjectMapper objectMapper,
                              JwtTokenService jwtTokenService) {
        this.objectMapper = objectMapper;
        this.jwtTokenService = jwtTokenService;
    }

    /**
     * Filter chain para el flujo OAuth2 Authorization Code (GitHub).
     *
     * securityMatcher("/oauth2/**", "/login/**") → este filter chain solo aplica a:
     *   GET /oauth2/authorization/github  → Spring genera URL de autorización GitHub
     *   GET /login/oauth2/code/github     → Spring recibe callback de GitHub
     *
     * Los demás requests (/api/v1/auth/**, /actuator/**) caen al SecurityConfig.
     *
     * SIN sessionManagement(STATELESS) → Spring puede usar sesión para el state OAuth2.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain gitHubSecurityFilterChain(HttpSecurity http, AuthenticationSuccessHandler gitHubSuccessHandler) throws Exception {
        http
                .securityMatcher("/oauth2/**", "/login/**")
                .csrf(AbstractHttpConfigurer::disable)
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(gitHubSuccessHandler)
                );
        return http.build();
    }

    /**
     * Handler invocado tras autenticación OAuth2 exitosa con GitHub.
     *
     * Atributos de OAuth2User (GitHub API — api.github.com/user):
     *   "login"  → username en GitHub (ej: "octocat") — SIEMPRE presente
     *   "name"   → nombre completo (puede ser null si no lo configuró)
     *   "email"  → email (null si el usuario no lo hace público en su perfil)
     *   "id"     → ID numérico único del usuario en GitHub
     *   "avatar_url" → URL del avatar
     *
     * Escribe el TokenResponse como JSON en la respuesta HTTP (sin redirect).
     * El cliente recibe el mismo formato TokenResponse que con POST /auth/login.
     */
    @Bean
    public AuthenticationSuccessHandler gitHubSuccessHandler() {

        return (HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
            OAuth2User oauth2User = oauthToken.getPrincipal();

            TokenResponse tokenResponse= jwtTokenService.generateTokensFromGitHub(oauth2User);

            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_OK);
            objectMapper.writeValue(response.getWriter(), tokenResponse);
        };
    }

    /**
     * Endpoint de inicio del flujo GitHub OAuth2.
     *
     * GET /api/v1/auth/login/oauth2/github
     *   → 302 redirect a /oauth2/authorization/github
     *   → Spring OAuth2 redirige a GitHub con los parámetros necesarios
     *
     * Este endpoint existe como "alias" amigable para clientes de la API
     * que conocen la ruta /api/v1/auth/** pero no la URL interna de Spring OAuth2.
     *
     * IMPORTANTE: Este RestController es un inner bean de GitHubOAuth2Config.
     * Solo existe cuando el perfil "github" está activo — igual que esta config.
     * El request llega a SecurityConfig.securityFilterChain (que tiene /api/v1/auth/** permitAll).
     */
    @RestController
    class GitHubRedirectController {

        @GetMapping("/api/v1/auth/login/oauth2/github")
        public void initiateGitHubLogin(HttpServletResponse response) throws IOException {
            // /oauth2/authorization/{registrationId} es el endpoint de Spring Security
            // que genera la URL completa de GitHub con client_id, scope, state y redirect_uri
            response.sendRedirect("/oauth2/authorization/github");
        }
    }
}
