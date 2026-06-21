# 🎬 Sistema de Reserva de Cine (Microservicios)

Este repositorio contiene la implementación del **Sistema de Reserva de Cine**, diseñado y estructurado mediante **Arquitectura Hexagonal**, **Domain-Driven Design (DDD)**, y comunicación inter-servicio mediante el **patrón SAGA Orquestado**.

El sistema está desarrollado con tecnologías de última generación: **Spring Boot 3.4+**, **Java 25**, **Spring Security (OAuth2/JWT)** y **PostgreSQL**.

---

## 🏗️ Arquitectura del Ecosistema

El ecosistema de microservicios consta de los siguientes componentes:

```
movie-reservation/
├── eureka-server/               # Puerto 8761: Descubrimiento de servicios (Service Registry)
├── config-server/               # Puerto 8888: Servidor de configuración centralizada (Config Server)
├── api-gateway/                 # Puerto 50000: Gateway de entrada, ruteo dinámico y balanceo de carga
├── auth-service/                # Puerto 50500: Proveedor de identidad y generación de tokens JWT
├── movie-service/               # Puerto 51100: Catálogo de películas y salas (screenings)
├── booking-service/             # Puerto 51200: Gestión persistente de reservas
├── booking-orchestrator-service/ # Puerto 51300: Orquestador SAGA de colocación de reservas
├── docker/                      # Configuración de infraestructura (PostgreSQL 5434 y pgAdmin)
└── README.md                    # Documentación general del sistema
```

---

## 🗄️ Bases de Datos
Cada microservicio de negocio posee su propio esquema para mantener el principio de *Database-per-service*.
Corren en una sola instancia de **PostgreSQL** (puerto **5434**):
*   `moviedb`: Usado por `movie-service` para películas y programaciones de salas.
*   `bookingdb`: Usado por `booking-service` para almacenar las órdenes y estados de las reservas.
*   `authdb`: Usado por `auth-service` para usuarios, credenciales y roles.

Las migraciones de bases de datos están automatizadas mediante **Flyway**.

---

## ⚡ Flujo de Negocio SAGA Orquestado

La creación de reservas se coordina mediante el microservicio **`booking-orchestrator-service`** utilizando transacciones locales y compensaciones ante fallos:

### 🎟️ Flujo de Reserva (`POST /api/v1/booking-placements`)
1.  **Paso 1**: El orquestador valida la disponibilidad de la función (`screening`) en `movie-service`.
2.  **Paso 2**: Obtiene el título de la película para registrar un snapshot del nombre de la película.
3.  **Paso 3**: Crea la reserva en estado `PENDING` en `booking-service`.
4.  **Paso 4**: Solicita a `movie-service` reservar el asiento (descuenta la capacidad disponible).
5.  **Paso 5**: Confirma la reserva a estado `CONFIRMED` en `booking-service`.

### ❌ Flujo de Compensación (Rollback)
Si falla el Paso 4 (por falta de asientos) o el Paso 5 (o cualquier error imprevisto de red/servidor), el orquestador dispara automáticamente las acciones de compensación en orden inverso:
*   **Compensación de Paso 4**: Libera el asiento reservado temporalmente en `movie-service`.
*   **Compensación de Paso 3**: Cambia el estado de la reserva a `CANCELLED` en `booking-service`.

---

## ⚙️ Requisitos para el Arranque Local
*   **Java 25** instalado.
*   **Maven** 3.9+.
*   **Docker Desktop**.

### Orden de Arranque Recomendado
1.  **Infraestructura**: `docker compose -f docker/docker-compose.yml up -d`
2.  **Eureka Server**: Iniciar `eureka-server` (Puerto 8761)
3.  **Config Server**: Iniciar `config-server` (Puerto 8888)
4.  **Microservicios de Negocio y Soporte**:
    *   `auth-service` (Puerto 50500)
    *   `movie-service` (Puerto 51100)
    *   `booking-service` (Puerto 51200)
    *   `booking-orchestrator-service` (Puerto 51300)
5.  **API Gateway**: Iniciar `api-gateway` (Puerto 50000)

---

## 🛡️ Resiliencia e Ingeniería del Caos (Resilience & Chaos)

El ecosistema cuenta con tolerancia a fallos configurable e ingeniería del caos integrada para validar el comportamiento del sistema ante caídas:

### 1. Perfiles de Resiliencia Intercambiables
Al iniciar `booking-orchestrator-service`, puedes elegir la estrategia de tolerancia a fallos mediante perfiles de Spring:
*   **Estrategia de Reintentos (Default / Retry)**: Iniciar el orquestador de manera normal (usa perfil `default` o especifica `-Dspring.profiles.active=dev,retry`). Usa `@Retry(name = "movieService")` de Resilience4j.
*   **Estrategia de Disyuntor (Circuit Breaker)**: Iniciar el orquestador especificando el perfil `circuit-breaker` (`-Dspring.profiles.active=dev,circuit-breaker`). Usa `@CircuitBreaker(name = "movieService", fallbackMethod = "fallbackReserveSeat")` y devuelve respuestas `503` con estado detallado (`Circuito Abierto` o `Fallo del Servicio`).

### 2. Pruebas de Ingeniería del Caos
Puedes inyectar fallos controlados en el `movie-service` para probar la resiliencia en tiempo real:
*   **Simular Fallo Temporal (Probar Retry)**: `PUT /movie-service/api/v1/chaos/error-after` con `{"attempts": 2}`. El orquestador reintentará automáticamente 2 veces y la transacción finalizará con éxito al 3er intento.
*   **Simular Caída Total (Probar Circuit Breaker)**: `PUT /movie-service/api/v1/chaos/error` con `{"rate": 1.0}`. Tras realizar 4 compras sucesivas fallidas (ventana mínima), el circuito pasará a **OPEN**. La 5ta llamada será bloqueada y cortada de inmediato en el orquestador regresando `503 Service Unavailable (Circuito Abierto)`.
*   **Desactivar Caos**: `DELETE /movie-service/api/v1/chaos` restablece los microservicios a la normalidad.
