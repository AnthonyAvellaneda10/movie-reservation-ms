package com.mitocode.rest.movieservice.chaos;

public record ChaosStatusResponse(
        String mode,
        long latencyMs,
        double errorRate,
        int failAfterAttempts,
        String description
) {}
