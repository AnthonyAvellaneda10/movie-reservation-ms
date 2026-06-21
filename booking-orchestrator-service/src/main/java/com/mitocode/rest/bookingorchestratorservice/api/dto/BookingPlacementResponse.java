package com.mitocode.rest.bookingorchestratorservice.api.dto;

import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.BookingStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record BookingPlacementResponse(
        UUID bookingId,
        UUID screeningId,
        String movieTitle,
        UUID customerId,
        BookingStatus status,
        BigDecimal totalAmount
) {}
