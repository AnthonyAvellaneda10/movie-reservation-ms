package com.mitocode.rest.bookingservice.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository {
    

    Booking save(Booking booking);

    Optional<Booking> findById(UUID id);

    List<Booking> findAll();

    void deleteById(UUID id);

    boolean existsById(UUID id);

}
