-- V3: Añadir restricciones CHECK para asegurar la integridad de datos en genre y rating

ALTER TABLE movies
    ADD CONSTRAINT chk_movies_genre
        CHECK (genre IN ('ACTION', 'COMEDY', 'DRAMA', 'HORROR', 'THRILLER', 'SCI_FI', 'ROMANCE', 'ANIMATION', 'OTHER'));
