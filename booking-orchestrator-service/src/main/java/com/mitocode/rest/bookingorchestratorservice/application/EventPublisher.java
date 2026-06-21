package com.mitocode.rest.bookingorchestratorservice.application;

import com.mitocode.rest.bookingorchestratorservice.domain.event.BookingCompletedEvent;
import com.mitocode.rest.bookingorchestratorservice.domain.event.BookingFailedEvent;

public interface EventPublisher {
    void publishBookingCompleted(BookingCompletedEvent event);
    void publishBookingFailed(BookingFailedEvent event);
}
