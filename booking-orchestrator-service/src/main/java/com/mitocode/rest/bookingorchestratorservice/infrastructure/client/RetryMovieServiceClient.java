package com.mitocode.rest.bookingorchestratorservice.infrastructure.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mitocode.rest.bookingorchestratorservice.exception.NoSeatsAvailableException;
import com.mitocode.rest.bookingorchestratorservice.exception.ScreeningNotFoundException;
import com.mitocode.rest.bookingorchestratorservice.exception.MovieNotFoundException;
import com.mitocode.rest.bookingorchestratorservice.exception.SagaException;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.MovieResponse;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.ScreeningResponse;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.config.ServiceUrlsProperties;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@Profile("!circuit-breaker")
public class RetryMovieServiceClient implements MovieServiceClient {

    private static final Logger log = LoggerFactory.getLogger(RetryMovieServiceClient.class);
    private final RestClient restClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper;

    public RetryMovieServiceClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            ServiceUrlsProperties properties,
            ObjectMapper objectMapper) {
        this.restClient = builder.build();
        this.baseUrl = properties.getMovieService().getUrl();
        this.objectMapper = objectMapper;
    }

    private String extractDetail(ClientHttpResponse response, String fallback) {
        try {
            ProblemDetail error = objectMapper.readValue(response.getBody(), ProblemDetail.class);
            if (error != null && error.getDetail() != null) {
                return error.getDetail();
            }
        } catch (Exception e) {
            log.warn("Failed to parse ProblemDetail from response body: {}", e.getMessage());
        }
        return fallback;
    }

    @Override
    public ScreeningResponse getScreening(UUID screeningId) {
        log.info("[RETRY-CLIENT] Calling movie-service to get screening: {}", screeningId);
        return restClient.get()
                .uri(baseUrl + "/screenings/{id}", screeningId)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                    throw new SagaException("Error de [[AUTENTICACION]] al obtener función: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                    throw new SagaException("Error de [[AUTORIZACION]] al obtener función: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (req, res) -> {
                    throw new ScreeningNotFoundException(extractDetail(res, "Screening not found with ID: " + screeningId));
                })
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new SagaException("Error del [[CLIENTE]] al obtener función: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new SagaException("Error del [[SERVIDOR]] al obtener función: " + res.getStatusCode());
                })
                .body(ScreeningResponse.class);
    }

    @Override
    public MovieResponse getMovie(UUID movieId) {
        log.info("[RETRY-CLIENT] Calling movie-service to get movie: {}", movieId);
        return restClient.get()
                .uri(baseUrl + "/movies/{id}", movieId)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                    throw new SagaException("Error de [[AUTENTICACION]] al obtener película: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                    throw new SagaException("Error de [[AUTORIZACION]] al obtener película: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (req, res) -> {
                    throw new MovieNotFoundException(extractDetail(res, "Movie not found with ID: " + movieId));
                })
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new SagaException("Error del [[CLIENTE]] al obtener película: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new SagaException("Error del [[SERVIDOR]] al obtener película: " + res.getStatusCode());
                })
                .body(MovieResponse.class);
    }

    @Retry(name = "movieService")
    @Override
    public void reserveSeat(UUID screeningId) {
        log.info("[RETRY-CLIENT] Calling movie-service to reserve seat for screening: {}", screeningId);
        restClient.patch()
                .uri(baseUrl + "/screenings/{id}/reserve", screeningId)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                    throw new SagaException("Error de [[AUTENTICACION]] al reservar asiento: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                    throw new SagaException("Error de [[AUTORIZACION]] al reservar asiento: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNPROCESSABLE_ENTITY), (req, res) -> {
                    throw new NoSeatsAvailableException(extractDetail(res, "No seats available for screening"));
                })
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new SagaException("Error del [[CLIENTE]] al reservar asiento: " + res.getStatusCode());
                })
                .toBodilessEntity();
    }

    @Override
    public void releaseSeat(UUID screeningId) {
        log.info("[RETRY-CLIENT] Calling movie-service to release seat for screening: {}", screeningId);
        try {
            restClient.patch()
                    .uri(baseUrl + "/screenings/{id}/release", screeningId)
                    .retrieve()
                    .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                        throw new SagaException("Error de [[AUTENTICACION]] al liberar asiento: " + res.getStatusCode());
                    })
                    .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                        throw new SagaException("Error de [[AUTORIZACION]] al liberar asiento: " + res.getStatusCode());
                    })
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        throw new SagaException("Error del [[CLIENTE]] al liberar asiento: " + res.getStatusCode());
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new SagaException("Error del [[SERVIDOR]] al liberar asiento: " + res.getStatusCode());
                    })
                    .toBodilessEntity();
            log.info("[RETRY-CLIENT] Successfully released seat for screening: {}", screeningId);
        } catch (Exception e) {
            log.error("[RETRY-CLIENT] Failed to release seat for screening: {} - compensation required: {}", screeningId, e.getMessage());
        }
    }
}
