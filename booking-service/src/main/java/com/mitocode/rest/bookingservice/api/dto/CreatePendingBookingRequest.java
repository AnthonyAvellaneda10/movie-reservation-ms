package com.mitocode.rest.bookingservice.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreatePendingBookingRequest(

        @NotNull
        UUID screeningId,

        @NotBlank
        String movieTitle,

        @NotNull
        UUID customerId,

        @NotNull
        @DecimalMin(value = "0.01", message = "El monto total debe ser mayor a 0")
        BigDecimal totalAmount

) {
}