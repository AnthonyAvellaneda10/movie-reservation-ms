-- V2: Añadir restricción CHECK para el enum de status e insertar datos de prueba

ALTER TABLE bookings
    ADD CONSTRAINT chk_bookings_status
        CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED'));

-- Insertar datos de prueba para bookings
INSERT INTO bookings (id, screening_id, movie_title, customer_id, status, total_amount, created_at, updated_at) VALUES
    ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b11', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c11', 'Inception', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d11', 'CONFIRMED', 25.50, NOW(), NOW()),
    ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b22', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c11', 'Inception', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d22', 'PENDING', 12.00, NOW(), NOW()),
    ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380b33', 'c0eebc99-9c0b-4ef8-bb6d-6bb9bd380c22', 'The Dark Knight', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380d11', 'CANCELLED', 15.00, NOW(), NOW());
