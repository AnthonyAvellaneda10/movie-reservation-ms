package com.mitocode.rest.bookingorchestratorservice.infrastructure.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mitocode.rest.bookingorchestratorservice.exception.BookingNotFoundException;
import com.mitocode.rest.bookingorchestratorservice.exception.BookingStatusConflictException;
import com.mitocode.rest.bookingorchestratorservice.exception.SagaException;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.BookingResponse;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.CreateBookingRequest;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.config.ServiceUrlsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class BookingServiceClient {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceClient.class);
    private final RestClient restClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper;

    public BookingServiceClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            ServiceUrlsProperties properties,
            ObjectMapper objectMapper) {
        this.restClient = builder.build();
        this.baseUrl = properties.getBookingService().getUrl();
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

    public BookingResponse createBooking(CreateBookingRequest request) {
        log.info("Calling booking-service to create booking in PENDING state");
        return restClient.post()
                .uri(baseUrl + "/bookings")
                .body(request)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                    throw new SagaException("Error de [[AUTENTICACION]] al crear reserva: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                    throw new SagaException("Error de [[AUTORIZACION]] al crear reserva: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new SagaException("Error del [[CLIENTE]] al crear reserva: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new SagaException("Error del [[SERVIDOR]] al crear reserva: " + res.getStatusCode());
                })
                .body(BookingResponse.class);
    }

    public BookingResponse getBooking(UUID bookingId) {
        log.info("Calling booking-service to get booking: {}", bookingId);
        return restClient.get()
                .uri(baseUrl + "/bookings/{id}", bookingId)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                    throw new SagaException("Error de [[AUTENTICACION]] al obtener reserva: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                    throw new SagaException("Error de [[AUTORIZACION]] al obtener reserva: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (req, res) -> {
                    throw new BookingNotFoundException(extractDetail(res, "Booking not found with ID: " + bookingId));
                })
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new SagaException("Error del [[CLIENTE]] al obtener reserva: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new SagaException("Error del [[SERVIDOR]] al obtener reserva: " + res.getStatusCode());
                })
                .body(BookingResponse.class);
    }

    public BookingResponse confirmBooking(UUID bookingId) {
        log.info("Calling booking-service to confirm booking: {}", bookingId);
        return restClient.patch()
                .uri(baseUrl + "/bookings/{id}/confirm", bookingId)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                    throw new SagaException("Error de [[AUTENTICACION]] al confirmar reserva: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                    throw new SagaException("Error de [[AUTORIZACION]] al confirmar reserva: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (req, res) -> {
                    throw new BookingNotFoundException(extractDetail(res, "Booking not found with ID: " + bookingId));
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.CONFLICT), (req, res) -> {
                    throw new BookingStatusConflictException(extractDetail(res, "Booking status conflict occurred"));
                })
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new SagaException("Error del [[CLIENTE]] al confirmar reserva: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new SagaException("Error del [[SERVIDOR]] al confirmar reserva: " + res.getStatusCode());
                })
                .body(BookingResponse.class);
    }

    public BookingResponse cancelBooking(UUID bookingId) {
        log.info("Calling booking-service to cancel booking: {}", bookingId);
        return restClient.patch()
                .uri(baseUrl + "/bookings/{id}/cancel", bookingId)
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (req, res) -> {
                    throw new SagaException("Error de [[AUTENTICACION]] al cancelar reserva: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.FORBIDDEN), (req, res) -> {
                    throw new SagaException("Error de [[AUTORIZACION]] al cancelar reserva: " + res.getStatusCode());
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (req, res) -> {
                    throw new BookingNotFoundException(extractDetail(res, "Booking not found with ID: " + bookingId));
                })
                .onStatus(status -> status.isSameCodeAs(HttpStatus.CONFLICT), (req, res) -> {
                    throw new BookingStatusConflictException(extractDetail(res, "Booking status conflict occurred"));
                })
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new SagaException("Error del [[CLIENTE]] al cancelar reserva: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new SagaException("Error del [[SERVIDOR]] al cancelar reserva: " + res.getStatusCode());
                })
                .body(BookingResponse.class);
    }
}
