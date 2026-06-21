package com.mitocode.rest.bookingorchestratorservice.application;

import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementRequest;
import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementResponse;

import java.util.UUID;

public interface SagaOrchestrator {
    BookingPlacementResponse placeBooking(BookingPlacementRequest request);
    BookingPlacementResponse cancelBooking(UUID bookingId);
}
