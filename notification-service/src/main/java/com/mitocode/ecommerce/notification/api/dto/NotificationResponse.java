package com.mitocode.ecommerce.notification.api.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String message,
        Instant sentAt
) {}
