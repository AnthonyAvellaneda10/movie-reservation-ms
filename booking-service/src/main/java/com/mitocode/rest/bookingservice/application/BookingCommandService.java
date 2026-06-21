package com.mitocode.rest.bookingservice.application;

import java.math.BigDecimal;
import java.util.UUID;

import com.mitocode.rest.bookingservice.api.dto.BookingResponse;

public interface BookingCommandService {

    /**
     * PASO 2 DE LA SAGA:
     * Crear booking en estado PENDING.
     */
    UUID createPendingBooking(
            UUID screeningId,
            String movieTitle,
            UUID customerId,
            BigDecimal totalAmount
    );

    /**
     * PASO 4 DE LA SAGA:
     * Confirmar booking.
     */
    BookingResponse confirmBooking(UUID bookingId);

    /**
     * COMPENSACIÓN:
     * Cancelar booking localmente si la SAGA falla.
     */
    void cancelLocally(UUID bookingId);
}