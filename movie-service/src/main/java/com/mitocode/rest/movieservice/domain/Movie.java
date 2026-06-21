package com.mitocode.rest.movieservice.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "movies")
@EntityListeners(AuditingEntityListener.class)
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 255)
    private String director;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Genre genre;

    @Column(name = "duration_min", nullable = false)
    private int durationMin;

    @Column(nullable = false, length = 50)
    private String rating;

    @Column(nullable = false)
    private boolean active = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Movie() {}

    public static Movie create(String title, String director, Genre genre, int durationMin, String rating) {
        var movie = new Movie();
        movie.title = title;
        movie.director = director;
        movie.genre = genre;
        movie.durationMin = durationMin;
        movie.rating = rating;
        return movie;
    }

    // Getters
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public Genre getGenre() { return genre; }
    public int getDurationMin() { return durationMin; }
    public String getRating() { return rating; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    // Setters for updates
    public void setTitle(String title) { this.title = title; }
    public void setDirector(String director) { this.director = director; }
    public void setGenre(Genre genre) { this.genre = genre; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }
    public void setRating(String rating) { this.rating = rating; }

    // Business Methods
    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}
