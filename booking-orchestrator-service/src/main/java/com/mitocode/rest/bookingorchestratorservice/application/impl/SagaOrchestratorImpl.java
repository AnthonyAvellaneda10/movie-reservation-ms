package com.mitocode.rest.bookingorchestratorservice.application.impl;

import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementRequest;
import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementResponse;
import com.mitocode.rest.bookingorchestratorservice.application.SagaOrchestrator;
import com.mitocode.rest.bookingorchestratorservice.exception.SagaException;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.BookingServiceClient;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.MovieServiceClient;
import com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.BookingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SagaOrchestratorImpl implements SagaOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(SagaOrchestratorImpl.class);

    private final MovieServiceClient movieClient;
    private final BookingServiceClient bookingClient;
    private final com.mitocode.rest.bookingorchestratorservice.application.EventPublisher eventPublisher;

    public SagaOrchestratorImpl(MovieServiceClient movieClient, 
                                BookingServiceClient bookingClient,
                                com.mitocode.rest.bookingorchestratorservice.application.EventPublisher eventPublisher) {
        this.movieClient = movieClient;
        this.bookingClient = bookingClient;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public BookingPlacementResponse placeBooking(BookingPlacementRequest request) {
        log.info("SAGA Booking Placement Transaction Started — customerId: {}, screeningId: {}", request.customerId(), request.screeningId());

        UUID bookingId = null;
        boolean seatReserved = false;

        try {
            // Paso 1: Verificar función disponible
            log.info("SAGA Step [1/5] - Checking screening availability in movie-service");
            var screening = movieClient.getScreening(request.screeningId());
            if (screening.availableSeats() <= 0) {
                log.warn("SAGA Step [1/5] Failed - No seats available for screening: {}", request.screeningId());
                throw new com.mitocode.rest.bookingorchestratorservice.exception.NoSeatsAvailableException("No seats available for screening with ID: " + request.screeningId());
            }
            if (!screening.active()) {
                log.warn("SAGA Step [1/5] Failed - Screening is not active: {}", request.screeningId());
                throw new SagaException("La función no se encuentra activa: " + request.screeningId());
            }
            log.info("SAGA Step [1/5] Success - Screening is active with {} available seats", screening.availableSeats());

            // Paso 2: Obtener movieTitle para el snapshot
            log.info("SAGA Step [2/5] - Fetching movie details for movie: {}", screening.movieId());
            var movie = movieClient.getMovie(screening.movieId());
            log.info("SAGA Step [2/5] Success - Movie title retrieved: '{}'", movie.title());

            // Paso 3: Crear booking en estado PENDING
            log.info("SAGA Step [3/5] - Creating booking in PENDING state in booking-service");
            var pendingBooking = bookingClient.createBooking(
                    new com.mitocode.rest.bookingorchestratorservice.infrastructure.client.dto.CreateBookingRequest(
                            request.screeningId(),
                            movie.title(),
                            request.customerId(),
                            request.totalAmount()
                    )
            );
            bookingId = pendingBooking.id();
            log.info("SAGA Step [3/5] Success - Pending booking created with ID: {}", bookingId);

            // Paso 4: Reservar asiento en movie-service
            log.info("SAGA Step [4/5] - Reserving seat in movie-service");
            
            movieClient.reserveSeat(request.screeningId());
            seatReserved = true;
            log.info("SAGA Step [4/5] Success - Seat successfully reserved");

            // Paso 5: Confirmar booking
            log.info("SAGA Step [5/5] - Confirming booking in booking-service");

            var confirmedBooking = bookingClient.confirmBooking(bookingId);
            log.info("SAGA Step [5/5] Success - Booking confirmed successfully");

            log.info("SAGA Booking Placement Transaction Completed Successfully — bookingId: {}", confirmedBooking.id());

            // Publicar evento en Kafka (asíncrono)
            eventPublisher.publishBookingCompleted(
                    new com.mitocode.rest.bookingorchestratorservice.domain.event.BookingCompletedEvent(
                            confirmedBooking.id(),
                            confirmedBooking.customerId(),
                            confirmedBooking.screeningId(),
                            confirmedBooking.movieTitle(),
                            confirmedBooking.totalAmount(),
                            java.time.Instant.now()
                    )
            );

            return new BookingPlacementResponse(
                    confirmedBooking.id(),
                    confirmedBooking.screeningId(),
                    confirmedBooking.movieTitle(),
                    confirmedBooking.customerId(),
                    confirmedBooking.status(),
                    confirmedBooking.totalAmount()
            );

        } catch (Exception ex) {
            log.error("SAGA Booking Placement Transaction Failed. Executing compensating actions. Reason: {}", ex.getMessage());

            final UUID failureBookingId = bookingId;

            if (seatReserved) {
                compensate("release_seat", () -> movieClient.releaseSeat(request.screeningId()));
            }

            if (failureBookingId != null) {
                compensate("cancel_booking", () -> bookingClient.cancelBooking(failureBookingId));
            }

            // Publicar evento de fallo en Kafka (asíncrono)
            eventPublisher.publishBookingFailed(
                    new com.mitocode.rest.bookingorchestratorservice.domain.event.BookingFailedEvent(
                            request.customerId(),
                            request.screeningId(),
                            "place_booking",
                            ex.getMessage(),
                            java.time.Instant.now()
                    )
            );

            throw ex;
        }
    }

    @Override
    public BookingPlacementResponse cancelBooking(UUID bookingId) {
        log.info("SAGA Booking Cancellation Transaction Started — bookingId: {}", bookingId);

        // Paso 1: Verificar que la reserva existe y no está ya cancelada
        log.info("SAGA Cancellation Step [1/3] - Fetching current booking state");
        var booking = bookingClient.getBooking(bookingId);
        if (booking.status() == BookingStatus.CANCELLED) {
            log.warn("SAGA Cancellation Step [1/3] Failed - Booking is already CANCELLED: {}", bookingId);
            throw new SagaException("La reserva ya se encuentra cancelada.");
        }
        log.info("SAGA Cancellation Step [1/3] Success - Booking is in state: {}", booking.status());

        // Paso 2: Cancelar la reserva localmente en booking-service
        log.info("SAGA Cancellation Step [2/3] - Cancelling booking in booking-service");
        var cancelledBooking = bookingClient.cancelBooking(bookingId);
        log.info("SAGA Cancellation Step [2/3] Success - Booking cancelled");

        // Paso 3: Liberar el asiento en movie-service (best-effort)
        log.info("SAGA Cancellation Step [3/3] - Releasing seat in movie-service (best-effort)");
        compensate("release_seat", () -> movieClient.releaseSeat(booking.screeningId()));

        log.info("SAGA Booking Cancellation Transaction Completed Successfully — bookingId: {}", bookingId);
        return new BookingPlacementResponse(
                cancelledBooking.id(),
                cancelledBooking.screeningId(),
                cancelledBooking.movieTitle(),
                cancelledBooking.customerId(),
                cancelledBooking.status(),
                cancelledBooking.totalAmount()
        );
    }

    private void compensate(String step, Runnable action) {
        try {
            log.info("SAGA Compensation -> Executing compensating step: '{}'", step);
            action.run();
            log.info("SAGA Compensation -> Compensating step '{}' executed successfully", step);
        } catch (Exception ex) {
            log.error("SAGA Compensation -> Compensating step '{}' failed! Manual intervention may be required. Error: {}", step, ex.getMessage());
        }
    }
}
