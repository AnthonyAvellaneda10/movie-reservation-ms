package com.mitocode.ecommerce.notification.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SendNotificationRequest(
        @NotNull UUID orderId,
        @NotNull UUID customerId,
        @NotBlank String message
) {}
