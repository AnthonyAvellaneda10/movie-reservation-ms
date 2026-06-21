package com.mitocode.rest.bookingorchestratorservice.api;

import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementRequest;
import com.mitocode.rest.bookingorchestratorservice.api.dto.BookingPlacementResponse;
import com.mitocode.rest.bookingorchestratorservice.application.SagaOrchestrator;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/booking-placements")
public class BookingOrchestratorController implements BookingOrchestratorControllerDocs {

    private static final Logger log = LoggerFactory.getLogger(BookingOrchestratorController.class);
    private final SagaOrchestrator sagaOrchestrator;

    public BookingOrchestratorController(SagaOrchestrator sagaOrchestrator) {
        this.sagaOrchestrator = sagaOrchestrator;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')") // Solo usuarios con ROLE_ADMIN pueden colocar reservas
    @Override
    public ResponseEntity<BookingPlacementResponse> placeBooking(@Valid @RequestBody BookingPlacementRequest request) {
        log.info("################################ placeBooking STARTED #######################################");
        log.info("Request body: {}", request);

        var response = sagaOrchestrator.placeBooking(request);

        // Genera la URI de consulta apuntando al recurso REST oficial de bookings del booking-service
        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/bookings/{id}")
                .buildAndExpand(response.bookingId())
                .toUri();

        log.info("Response Location header: {}", location);
        log.info("################################ placeBooking SUCCESS #######################################");
        return ResponseEntity.created(location).body(response);
    }

    @PatchMapping("/{id}/cancel")
    @Override
    public ResponseEntity<BookingPlacementResponse> cancelBooking(@PathVariable UUID id) {
        log.info("################################ cancelBooking STARTED ######################################");
        log.info("Booking ID to cancel: {}", id);

        var response = sagaOrchestrator.cancelBooking(id);

        log.info("################################ cancelBooking SUCCESS ######################################");
        return ResponseEntity.ok(response);
    }
}
