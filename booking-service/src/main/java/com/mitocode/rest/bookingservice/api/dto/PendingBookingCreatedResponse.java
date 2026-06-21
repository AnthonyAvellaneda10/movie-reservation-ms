package com.mitocode.rest.bookingservice.api.dto;

import java.util.UUID;

public record PendingBookingCreatedResponse(
        UUID bookingId,
        String status
) {
}