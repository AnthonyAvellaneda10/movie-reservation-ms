package com.mitocode.rest.movieservice.exception;

import java.util.UUID;

public class NoSeatsAvailableException extends RuntimeException {

    private final UUID screeningId;

    public NoSeatsAvailableException(UUID screeningId) {
        super("No seats available for screening with ID: " + screeningId);
        this.screeningId = screeningId;
    }

    public UUID getScreeningId() {
        return screeningId;
    }
}
