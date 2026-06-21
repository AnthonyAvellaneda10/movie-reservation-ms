package com.mitocode.rest.bookingservice.infrastructure.persistence;

import com.mitocode.rest.bookingservice.domain.Booking;
import com.mitocode.rest.bookingservice.domain.BookingRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Adaptador de persistencia: implementa el puerto BookingRepository
 * usando Spring Data JPA.
 *
 * Spring Data genera automáticamente la implementación de métodos como:
 * save, findById, findAll, deleteById, existsById.
 *
 * El dominio trabaja contra BookingRepository,
 * mientras que este adaptador vive en infrastructure.
 */
public interface JpaBookingRepository extends JpaRepository<Booking, UUID>, BookingRepository {
}