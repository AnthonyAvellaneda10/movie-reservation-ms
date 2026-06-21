package com.mitocode.rest.bookingorchestratorservice.api;

import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementRequest;
import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

@Tag(name = "Bookings SAGA Orchestrator", description = "Endpoints para la orquestación SAGA de reserva y cancelación de cine")
public interface BookingOrchestratorControllerDocs {

    @Operation(
            summary = "Iniciar SAGA de reserva de entradas",
            description = "Ejecuta los pasos de validación de función, creación de reserva pendiente, descuento de asientos y confirmación de la reserva. (POST /booking-placements)",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Reserva completada y confirmada con éxito",
                    content = @Content(schema = @Schema(implementation = BookingPlacementResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Error de invariantes de negocio (sin asientos libres o función inactiva)",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No autorizado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    ResponseEntity<BookingPlacementResponse> placeBooking(BookingPlacementRequest request);

    @Operation(
            summary = "Cancelar reserva (SAGA inverso)",
            description = "Cancela la reserva localmente y libera el asiento descontado en movie-service de forma best-effort. (PATCH /booking-placements/{id}/cancel)",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Reserva cancelada y asiento liberado con éxito",
                    content = @Content(schema = @Schema(implementation = BookingPlacementResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "La reserva ya se encuentra cancelada",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No autorizado",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    ResponseEntity<BookingPlacementResponse> cancelBooking(
            @Parameter(description = "ID único de la reserva a cancelar", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            UUID id);
}
