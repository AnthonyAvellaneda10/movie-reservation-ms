package com.mitocode.rest.movieservice.domain;

import com.mitocode.rest.movieservice.exception.NoSeatsAvailableException;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "screenings")
@EntityListeners(AuditingEntityListener.class)
public class Screening {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "movie_id", nullable = false)
    private UUID movieId;

    @Column(nullable = false, length = 100)
    private String room;

    @Column(name = "show_at", nullable = false)
    private LocalDateTime showAt;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    @Column(name = "available_seats", nullable = false)
    private int availableSeats;

    @Column(nullable = false)
    private boolean active = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Screening() {}

    public static Screening create(UUID movieId, String room, LocalDateTime showAt, int totalSeats) {
        var screening = new Screening();
        screening.movieId = movieId;
        screening.room = room;
        screening.showAt = showAt;
        screening.totalSeats = totalSeats;
        screening.availableSeats = totalSeats; // Al inicio, todos los asientos están disponibles
        return screening;
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getMovieId() { return movieId; }
    public String getRoom() { return room; }
    public LocalDateTime getShowAt() { return showAt; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    // Setters
    public void setRoom(String room) { this.room = room; }
    public void setShowAt(LocalDateTime showAt) { this.showAt = showAt; }
    public void setMovieId(UUID movieId) { this.movieId = movieId; }

    // Métodos de negocio
    public void reserve() {
        if (this.availableSeats <= 0) {
            throw new NoSeatsAvailableException(this.id);
        }
        this.availableSeats--;
    }

    public void release() {
        if (this.availableSeats >= this.totalSeats) {
            throw new IllegalStateException("Available seats cannot exceed total seats");
        }
        this.availableSeats++;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}
