package com.mitocode.rest.bookingorchestratorservice.exception;

/**
 * Error fatal durante la ejecución del SAGA.
 */
public class SagaException extends RuntimeException {
    
    public SagaException(String message) {
        super(message);
    }

    public SagaException(String message, Throwable cause) {
        super(message, cause);
    }
}
