package com.mitocode.rest.bookingorchestratorservice.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record BookingPlacementRequest(
        @NotNull(message = "El ID de la función es obligatorio")
        UUID screeningId,

        @NotNull(message = "El ID del cliente es obligatorio")
        UUID customerId,

        @NotNull(message = "El monto total es obligatorio")
        @DecimalMin(value = "0.01", message = "El monto total debe ser mayor a cero")
        BigDecimal totalAmount
) {}
