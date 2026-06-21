package com.mitocode.rest.movieservice.api;

import com.mitocode.rest.movieservice.api.dto.MovieRequest;
import com.mitocode.rest.movieservice.api.dto.MovieResponse;
import com.mitocode.rest.movieservice.api.dto.WelcomeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Tag(name = "Movies", description = "Endpoints para la gestión del catálogo de películas")
public interface MovieControllerDocs {

    @Operation(summary = "Endpoint de bienvenida de diagnóstico (Público)")
    ResponseEntity<WelcomeResponse> hello(String requestId);

    @Operation(
            summary = "Registrar una nueva película",
            description = "Crea una nueva película en el catálogo. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Película creada con éxito",
                    headers = @Header(
                            name = "Location",
                            description = "URI de la película creada",
                            schema = @Schema(type = "string", format = "uri")
                    ),
                    content = @Content(schema = @Schema(implementation = MovieResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<MovieResponse> create(MovieRequest request);

    @Operation(
            summary = "Listar todas las películas",
            description = "Devuelve una lista de todas las películas registradas en el catálogo. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista devuelta con éxito"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<List<MovieResponse>> findAll();

    @Operation(
            summary = "Obtener película por ID",
            description = "Devuelve los detalles de una película específica por su UUID. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Película encontrada"),
            @ApiResponse(responseCode = "404", description = "Película no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<MovieResponse> findById(UUID id);

    @Operation(
            summary = "Actualizar película",
            description = "Actualiza todos los campos de una película específica. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Película actualizada con éxito"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Película no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<MovieResponse> update(UUID id, MovieRequest request);

    @Operation(
            summary = "Eliminar película",
            description = "Elimina permanentemente una película del catálogo. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Película eliminada con éxito"),
            @ApiResponse(responseCode = "404", description = "Película no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<Void> delete(UUID id);

    @Operation(
            summary = "Activar película",
            description = "Cambia el estado de la película a activo (disponible). Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Película activada con éxito"),
            @ApiResponse(responseCode = "404", description = "Película no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<MovieResponse> activate(UUID id);

    @Operation(
            summary = "Desactivar película",
            description = "Cambia el estado de la película a inactivo (no disponible). Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Película desactivada con éxito"),
            @ApiResponse(responseCode = "404", description = "Película no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<MovieResponse> deactivate(UUID id);
}
