-- ─────────────────────────────────────────────────────────────────────────────
-- Script de inicialización de bases de datos
--
-- PostgreSQL ejecuta este script automáticamente la PRIMERA VEZ que arranca
-- el contenedor (cuando el volumen está vacío).
--
-- La base de datos "productdb" ya fue creada por la variable POSTGRES_DB
-- del docker-compose. Aquí creamos las demás conforme avanzamos en el curso.
--
-- Para aplicar cambios aquí: make infra-clean && make infra-up
-- ─────────────────────────────────────────────────────────────────────────────

-- Módulo 02: product-service → productdb (ya creada por POSTGRES_DB)

-- Módulo 04: SAGA Happy Path
CREATE DATABASE moviedb;        -- movie-service
CREATE DATABASE bookingdb;    -- booking-service

GRANT ALL PRIVILEGES ON DATABASE screeningdb TO admin;
GRANT ALL PRIVILEGES ON DATABASE moviedb TO admin;
GRANT ALL PRIVILEGES ON DATABASE bookingdb TO admin;


-- Descomentar conforme se agreguen servicios en los siguientes módulos:
-- CREATE DATABASE customerdb;   -- customer-service
