package com.mitocode.rest.bookingorchestratorservice.infrastructure.client;

import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.MovieResponse;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.ScreeningResponse;

import java.util.UUID;

public interface MovieServiceClient {
    ScreeningResponse getScreening(UUID screeningId);
    MovieResponse getMovie(UUID movieId);
    void reserveSeat(UUID screeningId);
    void releaseSeat(UUID screeningId);
}
