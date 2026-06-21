package com.mitocode.rest.bookingservice.application;

import java.util.UUID;

import com.mitocode.rest.bookingservice.api.dto.BookingRequest;
import com.mitocode.rest.bookingservice.api.dto.BookingResponse;

public interface BookingService {

    BookingResponse createBooking(BookingRequest request);

    BookingResponse getBooking(UUID id);

    BookingResponse confirmBooking(UUID id);

    BookingResponse cancelBooking(UUID id);

}