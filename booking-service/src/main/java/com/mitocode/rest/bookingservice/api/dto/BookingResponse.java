package com.mitocode.rest.bookingservice.api.dto;

import com.mitocode.rest.bookingservice.domain.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Representa la información detallada de una reserva")
public record BookingResponse(
        @Schema(description = "ID único de la reserva (UUID)", example = "b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b11")
        UUID id,

        @Schema(description = "ID único de la función (screening) de cine asociada", example = "c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c11")
        UUID screeningId,

        @Schema(description = "Título de la película en el momento de la reserva", example = "Inception")
        String movieTitle,

        @Schema(description = "ID único del cliente que realizó la reserva", example = "d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d11")
        UUID customerId,

        @Schema(description = "Estado actual de la reserva (PENDING, CONFIRMED, CANCELLED)", example = "CONFIRMED")
        BookingStatus status,

        @Schema(description = "Monto total pagado o por pagar de la reserva", example = "25.50")
        BigDecimal totalAmount,

        @Schema(description = "Fecha y hora de creación de la reserva", example = "2026-06-13T17:11:57.185Z")
        Instant createdAt,

        @Schema(description = "Fecha y hora de la última actualización de la reserva", example = "2026-06-13T17:11:57.185Z")
        Instant updatedAt
) {}