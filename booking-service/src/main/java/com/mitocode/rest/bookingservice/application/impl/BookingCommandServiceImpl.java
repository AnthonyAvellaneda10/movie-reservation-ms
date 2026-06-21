package com.mitocode.rest.bookingservice.application.impl;

import java.math.BigDecimal;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mitocode.rest.bookingservice.api.dto.BookingResponse;
import com.mitocode.rest.bookingservice.application.BookingCommandService;
import com.mitocode.rest.bookingservice.domain.Booking;
import com.mitocode.rest.bookingservice.domain.BookingRepository;
import com.mitocode.rest.bookingservice.exception.BookingNotFoundException;

@Service
public class BookingCommandServiceImpl implements BookingCommandService {

    private static final Logger log = LoggerFactory.getLogger(BookingCommandServiceImpl.class);

    private final BookingRepository bookingRepository;

    public BookingCommandServiceImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public UUID createPendingBooking(UUID screeningId, String movieTitle, UUID customerId, BigDecimal totalAmount) {
        log.info("[SAGA Step] Creating local pending booking for customer: {} and screening: {}", customerId, screeningId);
        Booking booking = Booking.create(
                screeningId,
                movieTitle,
                customerId,
                totalAmount
        );
        Booking savedBooking = bookingRepository.save(booking);
        log.info("[SAGA Step] Local pending booking created successfully with ID: {}", savedBooking.getId());
        return savedBooking.getId();
    }

    @Override
    @Transactional
    public BookingResponse confirmBooking(UUID bookingId) {
        log.info("[SAGA Step] Confirming booking with ID: {}", bookingId);
        Booking booking = findBookingOrThrow(bookingId);

        booking.confirm();
        Booking savedBooking = bookingRepository.save(booking);
        log.info("[SAGA Step] Booking with ID: {} confirmed successfully", bookingId);

        return toResponse(savedBooking);
    }

    @Override
    @Transactional
    public void cancelLocally(UUID bookingId) {
        log.info("[SAGA Compensate] Cancelling booking locally with ID: {}", bookingId);
        Booking booking = findBookingOrThrow(bookingId);

        if (!booking.isCancelled()) {
            booking.cancel();
            bookingRepository.save(booking);
            log.info("[SAGA Compensate] Booking with ID: {} cancelled locally", bookingId);
        } else {
            log.info("[SAGA Compensate] Booking with ID: {} was already cancelled", bookingId);
        }
    }

    private Booking findBookingOrThrow(UUID bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> {
                    log.warn("Booking with ID {} not found in command service", bookingId);
                    return new BookingNotFoundException(bookingId);
                });
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getScreeningId(),
                booking.getMovieTitle(),
                booking.getCustomerId(),
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }
}