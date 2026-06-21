package com.mitocode.rest.bookingorchestratorservice.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BookingCompletedEvent(
        UUID bookingId,
        UUID customerId,
        UUID screeningId,
        String movieTitle,
        BigDecimal totalAmount,
        Instant timestamp
) {}
