package com.mitocode.rest.movieservice.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa los datos devueltos al consultar una función (screening)")
public record ScreeningResponse(
        @Schema(description = "ID único de la función (UUID)", example = "b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
        UUID id,

        @Schema(description = "ID de la película asociada", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
        UUID movieId,

        @Schema(description = "Sala de la función", example = "IMAX Room")
        String room,

        @Schema(description = "Fecha y hora de inicio de la función", example = "2026-06-15T19:30:00")
        LocalDateTime showAt,

        @Schema(description = "Capacidad total de la sala", example = "100")
        int totalSeats,

        @Schema(description = "Número de asientos disponibles para reserva", example = "98")
        int availableSeats,

        @Schema(description = "Indica si la función está disponible", example = "true")
        boolean active,

        @Schema(description = "Fecha de creación del registro")
        Instant createdAt,

        @Schema(description = "Fecha de última modificación del registro")
        Instant updatedAt
) {}
