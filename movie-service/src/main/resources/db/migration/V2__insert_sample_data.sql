-- V2: Datos de prueba para películas y funciones (screenings)

-- Insertar Películas con UUIDs estáticos para relacionar con las funciones fácilmente
INSERT INTO movies (id, title, director, genre, duration_min, rating) VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Inception', 'Christopher Nolan', 'SCI_FI', 148, 'PG-13'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'The Dark Knight', 'Christopher Nolan', 'ACTION', 152, 'PG-13');

-- Insertar Funciones de Cine (screenings)
INSERT INTO screenings (movie_id, room, show_at, total_seats, available_seats) VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'IMAX Room', '2026-06-15 19:30:00', 100, 100),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Room 2', '2026-06-16 16:00:00', 50, 50),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'IMAX Room', '2026-06-15 22:30:00', 100, 100);
