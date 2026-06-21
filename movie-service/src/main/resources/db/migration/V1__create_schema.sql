-- V1: Creación de las tablas movies y screenings
-- TIMESTAMPTZ se usa para campos de auditoría (created_at, updated_at).
-- TIMESTAMP se usa para show_at ya que la hora de la función es local al cine.

CREATE TABLE movies (
    id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    title        VARCHAR(255) NOT NULL,
    director     VARCHAR(255) NOT NULL,
    genre        VARCHAR(50)  NOT NULL,
    duration_min INT          NOT NULL,
    rating       VARCHAR(50)  NOT NULL,
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_duration_positive CHECK (duration_min > 0)
);

CREATE TABLE screenings (
    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    movie_id        UUID         NOT NULL REFERENCES movies(id) ON DELETE CASCADE,
    room            VARCHAR(100) NOT NULL,
    show_at         TIMESTAMP    NOT NULL,
    total_seats     INT          NOT NULL,
    available_seats INT          NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_total_seats_positive CHECK (total_seats >= 0),
    CONSTRAINT chk_available_seats_valid CHECK (available_seats >= 0 AND available_seats <= total_seats)
);

CREATE INDEX idx_movies_active ON movies (active);
CREATE INDEX idx_screenings_movie_id ON screenings (movie_id);
CREATE INDEX idx_screenings_active ON screenings (active);
