package com.mitocode.rest.movieservice.api.dto;

import com.mitocode.rest.movieservice.domain.Genre;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Representa los datos requeridos para crear o actualizar una película")
public record MovieRequest(
        @Schema(description = "Título de la película", example = "Inception")
        @NotBlank(message = "Title is required")
        String title,

        @Schema(description = "Director de la película", example = "Christopher Nolan")
        @NotBlank(message = "Director is required")
        String director,

        @Schema(description = "Género de la película", example = "SCI_FI")
        @NotNull(message = "Genre is required")
        Genre genre,

        @Schema(description = "Duración de la película en minutos", example = "148")
        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be greater than zero")
        Integer durationMin,

        @Schema(description = "Clasificación de la película (ej: PG-13, R)", example = "PG-13")
        @NotBlank(message = "Rating is required")
        String rating
) {}
