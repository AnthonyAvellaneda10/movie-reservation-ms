package com.mitocode.ecommerce.notification.chaos;

/**
 * Respuesta del estado de caos del consumer Kafka.
 */
public record KafkaChaosStatusResponse(
        String mode,
        int failFirstN,
        String description
) {}
