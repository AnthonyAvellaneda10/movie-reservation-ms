package com.mitocode.rest.movieservice.api.dto;

import com.mitocode.rest.movieservice.domain.Genre;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Representa los datos devueltos al consultar una película")
public record MovieResponse(
        @Schema(description = "ID único de la película (UUID)", example = "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11")
        UUID id,

        @Schema(description = "Título de la película", example = "Inception")
        String title,

        @Schema(description = "Director de la película", example = "Christopher Nolan")
        String director,

        @Schema(description = "Género de la película", example = "SCI_FI")
        Genre genre,

        @Schema(description = "Duración de la película en minutos", example = "148")
        int durationMin,

        @Schema(description = "Clasificación de la película", example = "PG-13")
        String rating,

        @Schema(description = "Indica si la película está activa en cartelera", example = "true")
        boolean active,

        @Schema(description = "Fecha de creación del registro")
        Instant createdAt,

        @Schema(description = "Fecha de última modificación del registro")
        Instant updatedAt
) {}
