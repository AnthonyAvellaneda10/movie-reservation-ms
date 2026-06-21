package com.mitocode.rest.bookingorchestratorservice.domain.event;

import java.time.Instant;
import java.util.UUID;

public record BookingFailedEvent(
        UUID customerId,
        UUID screeningId,
        String failedStep,
        String errorMessage,
        Instant timestamp
) {}
