package com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateBookingRequest(
        UUID screeningId,
        String movieTitle,
        UUID customerId,
        BigDecimal totalAmount
) {}
