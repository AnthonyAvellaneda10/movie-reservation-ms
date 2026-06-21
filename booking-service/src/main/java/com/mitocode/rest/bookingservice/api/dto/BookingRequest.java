package com.mitocode.rest.bookingservice.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Representa los datos requeridos para crear una reserva")
public record BookingRequest(
        @Schema(description = "ID único de la función (screening) de cine", example = "c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c11")
        @NotNull(message = "El ID de la función es obligatorio")
        UUID screeningId,

        @Schema(description = "Título de la película", example = "Inception")
        @NotBlank(message = "El título de la película es obligatorio")
        String movieTitle,

        @Schema(description = "ID único del cliente que realiza la reserva", example = "d0eebc99-9c0b-4ef8-bb6d-6bb9bd380d11")
        @NotNull(message = "El ID del cliente es obligatorio")
        UUID customerId,

        @Schema(description = "Monto total de la reserva", example = "15.00")
        @NotNull(message = "El monto total es obligatorio")
        @DecimalMin(value = "0.01", message = "El monto total debe ser mayor a cero")
        BigDecimal totalAmount
) {}