package com.mitocode.rest.movieservice.api;

import com.mitocode.rest.movieservice.api.dto.ScreeningRequest;
import com.mitocode.rest.movieservice.api.dto.ScreeningResponse;
import com.mitocode.rest.movieservice.application.ScreeningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/screenings")
@Tag(name = "Screenings", description = "Endpoints para la programación de funciones y reserva de asientos")
public class ScreeningController {

    private static final Logger log = LoggerFactory.getLogger(ScreeningController.class);

    private final ScreeningService screeningService;
    private final com.mitocode.rest.movieservice.chaos.ChaosService chaosService;

    public ScreeningController(ScreeningService screeningService, com.mitocode.rest.movieservice.chaos.ChaosService chaosService) {
        this.screeningService = screeningService;
        this.chaosService = chaosService;
    }

    @Operation(
            summary = "Programar una nueva función",
            description = "Crea una nueva función asociada a una película. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Función programada con éxito",
                    headers = @Header(
                            name = "Location",
                            description = "URI de la función programada",
                            schema = @Schema(type = "string", format = "uri")
                    ),
                    content = @Content(schema = @Schema(implementation = ScreeningResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "La película especificada no existe", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<ScreeningResponse> create(@Valid @RequestBody ScreeningRequest request) {
        log.info("Scheduling screening for movie: {} in room: {}", request.movieId(), request.room());
        var response = screeningService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Operation(
            summary = "Listar todas las funciones programadas",
            description = "Devuelve una lista de todas las funciones de cine programadas. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista devuelta con éxito"),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    public ResponseEntity<List<ScreeningResponse>> findAll() {
        log.info("Fetching all screenings");
        return ResponseEntity.ok(screeningService.findAll());
    }

    @Operation(
            summary = "Obtener función por ID",
            description = "Devuelve los detalles de una función específica por su UUID. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Función encontrada"),
            @ApiResponse(responseCode = "404", description = "Función no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ScreeningResponse> findById(
            @Parameter(description = "ID único de la función", example = "b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
            @PathVariable UUID id) {
        log.info("Fetching screening with id: {}", id);
        return ResponseEntity.ok(screeningService.findById(id));
    }

    @Operation(
            summary = "Eliminar función programada",
            description = "Elimina permanentemente una función programada. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Función eliminada con éxito"),
            @ApiResponse(responseCode = "404", description = "Función no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID único de la función", example = "b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
            @PathVariable UUID id) {
        log.info("Deleting screening with id: {}", id);
        screeningService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Reservar un asiento en la función (Descontar capacidad)",
            description = "Decrementa en 1 los asientos disponibles en la función especificada. Lanza un error 422 si no hay asientos libres. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva realizada con éxito (asiento descontado)"),
            @ApiResponse(responseCode = "404", description = "Función no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "No hay asientos disponibles en la función", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}/reserve")
    public ResponseEntity<ScreeningResponse> reserve(
            @Parameter(description = "ID único de la función", example = "b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
            @PathVariable UUID id) throws InterruptedException {
        log.info("Reserving seat for screening with id: {}", id);
        chaosService.applyCurrentChaos();
        return ResponseEntity.ok(screeningService.reserve(id));
    }

    @Operation(
            summary = "Liberar un asiento en la función (Compensador SAGA)",
            description = "Incrementa en 1 los asientos disponibles en la función especificada. Acción compensatoria por fallas en transacciones distribuidas. Requiere token Bearer JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Asiento liberado con éxito (asiento incrementado)"),
            @ApiResponse(responseCode = "404", description = "Función no encontrada", content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "No autorizado", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}/release")
    public ResponseEntity<ScreeningResponse> release(
            @Parameter(description = "ID único de la función", example = "b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
            @PathVariable UUID id) {
        log.info("Releasing seat for screening with id: {}", id);
        return ResponseEntity.ok(screeningService.release(id));
    }
}
