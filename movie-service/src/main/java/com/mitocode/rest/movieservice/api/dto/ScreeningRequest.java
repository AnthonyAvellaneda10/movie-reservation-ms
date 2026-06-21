package com.mitocode.rest.movieservice.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa los datos requeridos para programar una función (screening)")
public record ScreeningRequest(
        @Schema(description = "ID de la película asociada", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
        @NotNull(message = "Movie ID is required")
        UUID movieId,

        @Schema(description = "Sala del cine", example = "IMAX Room")
        @NotBlank(message = "Room is required")
        String room,

        @Schema(description = "Fecha y hora de inicio de la función", example = "2026-06-15T19:30:00")
        @NotNull(message = "Show time is required")
        LocalDateTime showAt,

        @Schema(description = "Capacidad total de asientos de la sala", example = "100")
        @NotNull(message = "Total seats is required")
        @Min(value = 1, message = "Total seats must be at least 1")
        Integer totalSeats
) {}
