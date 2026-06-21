package com.mitocode.rest.bookingservice.exception;

import java.util.UUID;

public class BookingNotFoundException extends RuntimeException {
    public BookingNotFoundException(UUID id) {
        super(String.format("Booking with ID %s was not found", id));
    }
}
