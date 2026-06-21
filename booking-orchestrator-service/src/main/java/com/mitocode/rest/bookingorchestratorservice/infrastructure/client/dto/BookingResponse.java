package com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID screeningId,
        String movieTitle,
        UUID customerId,
        BookingStatus status,
        BigDecimal totalAmount,
        Instant createdAt,
        Instant updatedAt
) {}
