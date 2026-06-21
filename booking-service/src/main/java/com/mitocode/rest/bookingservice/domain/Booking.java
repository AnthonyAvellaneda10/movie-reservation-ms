package com.mitocode.rest.bookingservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Agregado raíz del dominio: Reserva de una función de cine.
 *
 * Modelo de dominio enriquecido:
 * - La lógica de negocio vive en la entidad.
 * - Los estados de la reserva se controlan desde métodos de negocio.
 * - El servicio orquesta, pero la entidad protege sus propias reglas.
 *
 * movieTitle es un snapshot:
 * - Se copia desde la función al crear la reserva.
 * - No cambia aunque después cambie el nombre de la película.
 */
@Entity
@Table(name = "bookings")
@EntityListeners(AuditingEntityListener.class)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID screeningId;

    @Column(nullable = false, length = 255)
    private String movieTitle;

    @Column(nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private BookingStatus status;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * Constructor requerido por JPA.
     */
    public Booking() {
    }

    /**
     * Factory method: crea una reserva con estado inicial válido.
     *
     * Al crear una reserva:
     * - El estado inicial es PENDING.
     * - movieTitle se guarda como snapshot.
     * - totalAmount representa el precio total de la reserva.
     */
    public static Booking create(
            UUID screeningId,
            String movieTitle,
            UUID customerId,
            BigDecimal totalAmount
    ) {
        var booking = new Booking();
        booking.screeningId = screeningId;
        booking.movieTitle = movieTitle;
        booking.customerId = customerId;
        booking.totalAmount = totalAmount;
        booking.status = BookingStatus.PENDING;
        return booking;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public UUID getId() {
        return id;
    }

    public UUID getScreeningId() {
        return screeningId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    // ── Métodos de negocio ────────────────────────────────────────────────────

    /**
     * Confirma la reserva.
     *
     * Se usa cuando la SAGA finaliza correctamente:
     * - Stock reservado correctamente.
     * - Pago procesado correctamente.
     */
    public void confirm() {
        if (this.status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled reservation cannot be confirmed.");
        }

        this.status = BookingStatus.CONFIRMED;
    }

    /**
     * Cancela la reserva.
     *
     * Se usa para la SAGA de cancelación o como compensación
     * cuando falla algún paso del proceso.
     */
    public void cancel() {
        if (this.status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("The reservation has already been cancelled.");
        }

        this.status = BookingStatus.CANCELLED;
    }

    /**
     * Indica si la reserva está pendiente.
     */
    public boolean isPending() {
        return this.status == BookingStatus.PENDING;
    }

    /**
     * Indica si la reserva está confirmada.
     */
    public boolean isConfirmed() {
        return this.status == BookingStatus.CONFIRMED;
    }

    /**
     * Indica si la reserva está cancelada.
     */
    public boolean isCancelled() {
        return this.status == BookingStatus.CANCELLED;
    }
}