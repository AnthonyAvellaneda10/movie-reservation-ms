package com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto;

import java.util.UUID;

public record MovieResponse(
        UUID id,
        String title,
        String director,
        String genre,
        Integer durationMin,
        String rating,
        boolean active
) {}
