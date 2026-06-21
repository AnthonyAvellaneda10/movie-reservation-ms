package com.mitocode.rest.bookingorchestratorservice.exception;

public class BookingStatusConflictException extends RuntimeException {
    public BookingStatusConflictException(String message) {
        super(message);
    }
}
