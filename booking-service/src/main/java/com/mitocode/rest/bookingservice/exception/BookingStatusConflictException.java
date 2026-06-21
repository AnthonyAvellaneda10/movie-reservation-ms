package com.mitocode.rest.bookingservice.exception;

public class BookingStatusConflictException extends RuntimeException {
    public BookingStatusConflictException(String message) {
        super(message);
    }
}
