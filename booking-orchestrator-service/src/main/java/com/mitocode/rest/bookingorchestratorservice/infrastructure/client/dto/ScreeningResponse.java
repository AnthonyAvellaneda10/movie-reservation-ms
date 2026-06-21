package com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ScreeningResponse(
        UUID id,
        UUID movieId,
        String room,
        LocalDateTime showAt,
        Integer totalSeats,
        Integer availableSeats,
        boolean active
) {}
