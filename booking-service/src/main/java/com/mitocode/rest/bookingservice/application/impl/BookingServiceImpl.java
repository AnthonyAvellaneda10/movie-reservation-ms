package com.mitocode.rest.bookingservice.application.impl;

import java.math.BigDecimal;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mitocode.rest.bookingservice.api.dto.BookingRequest;
import com.mitocode.rest.bookingservice.api.dto.BookingResponse;
import com.mitocode.rest.bookingservice.application.BookingService;
import com.mitocode.rest.bookingservice.domain.Booking;
import com.mitocode.rest.bookingservice.domain.BookingRepository;
import com.mitocode.rest.bookingservice.exception.BookingNotFoundException;
import com.mitocode.rest.bookingservice.exception.BookingStatusConflictException;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    private final BookingRepository bookingRepository;

    public BookingServiceImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking for customer: {} on screening: {} for movie: {} with amount: {}",
                request.customerId(), request.screeningId(), request.movieTitle(), request.totalAmount());

        Booking booking = Booking.create(
                request.screeningId(),
                request.movieTitle(),
                request.customerId(),
                request.totalAmount()
        );

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created successfully with ID: {} and status: {}", savedBooking.getId(), savedBooking.getStatus());

        return mapToResponse(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBooking(UUID id) {
        log.info("Fetching booking with ID: {}", id);
        Booking booking = findBookingById(id);
        return mapToResponse(booking);
    }

    @Override
    public BookingResponse confirmBooking(UUID id) {
        log.info("Attempting to confirm booking with ID: {}", id);
        Booking booking = findBookingById(id);

        try {
            booking.confirm();
        } catch (IllegalStateException e) {
            log.warn("Failed to confirm booking with ID: {}. Reason: {}", id, e.getMessage());
            throw new BookingStatusConflictException(e.getMessage());
        }

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking with ID: {} confirmed successfully", id);

        return mapToResponse(savedBooking);
    }

    @Override
    public BookingResponse cancelBooking(UUID id) {
        log.info("Attempting to cancel booking with ID: {}", id);
        Booking booking = findBookingById(id);

        try {
            booking.cancel();
        } catch (IllegalStateException e) {
            log.warn("Failed to cancel booking with ID: {}. Reason: {}", id, e.getMessage());
            throw new BookingStatusConflictException(e.getMessage());
        }

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking with ID: {} canceled successfully", id);

        return mapToResponse(savedBooking);
    }

    private Booking findBookingById(UUID id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking with ID {} not found", id);
                    return new BookingNotFoundException(id);
                });
    }

    private BookingResponse mapToResponse(Booking booking) {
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