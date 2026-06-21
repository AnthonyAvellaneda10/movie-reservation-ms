package com.mitocode.rest.bookingorchestratorservice.exception;

public class MovieServiceUnavailableException extends RuntimeException {
    public MovieServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
