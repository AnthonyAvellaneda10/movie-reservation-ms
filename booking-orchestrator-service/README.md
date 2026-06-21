# 🎬 Booking Orchestrator Service (Orquestador SAGA)

Este microservicio se encarga de coordinar la transacción distribuida (patrón SAGA orquestado) para el proceso de creación y cancelación de reservas en el **Sistema de Reserva de Cine**.

---

## 🚀 Características Principales

*   **Orquestación de SAGA**: Controla secuencialmente el flujo de llamadas de negocio y coordina acciones de compensación (rollback) en caso de fallos en servicios downstream (`movie-service` y `booking-service`).
*   **Seguridad con OAuth2/JWT**: Protege endpoints mediante `@PreAuthorize("hasRole('ADMIN')")`, extrayendo y mapeando autoridades del JWT de forma limpia a través de `JwtAuthenticationConverter`.
*   **Manejo de Errores Robustos (RFC 7807)**: Lee dinámicamente respuestas de error en formato `ProblemDetail` de microservicios downstream mediante `ObjectMapper` e inyecta títulos y códigos de error detallados (ej: `400 Bad Request` con título `"SAGA Failed by No Seats Available in Movie Service"`).
*   **Endpoint de Diagnóstico**: Expone `/security/me` para verificar los roles y claims contenidos en el token JWT.

---

## 🛠️ Flujo de Colocación de Reservas (SAGA)

Cuando se envía una petición `POST /api/v1/booking-placements`, el orquestador ejecuta los siguientes pasos secuenciales:

```mermaid
sequenceDiagram
    autonumber
    actor Cliente
    participant Orquestador as booking-orchestrator-service
    participant Movie as movie-service
    participant Booking as booking-service

    Cliente->>Orquestador: POST /api/v1/booking-placements (JWT Admin)
    Orquestador->>Movie: GET /screenings/{id} (Valida capacidad)
    Movie-->>Orquestador: Detalles de screening (capacidad ok)
    Orquestador->>Movie: GET /movies/{id} (Detalle de película)
    Movie-->>Orquestador: Información de película (para el snapshot)
    Orquestador->>Booking: POST /bookings (Crea reserva PENDING)
    Booking-->>Orquestador: Reserva Creada (ID)
    Orquestador->>Movie: PATCH /screenings/{id}/reserve (Reserva asiento)
    
    alt Asientos Agotados o Error en Paso 4/5
        Movie-->>Orquestador: HTTP 422 (No Seats)
        Orquestador->>Booking: PATCH /bookings/{id}/cancel (Compensación)
        Orquestador-->>Cliente: HTTP 400 (SAGA Failed: No Seats Available)
    else Éxito en todos los pasos
        Movie-->>Orquestador: HTTP 200 OK (Asiento descontado)
        Orquestador->>Booking: PATCH /bookings/{id}/confirm (Confirma reserva)
        Booking-->>Orquestador: Reserva CONFIRMED
        Orquestador-->>Cliente: HTTP 201 Created (Reserva confirmada)
    end
```

---

## 🔌 API Endpoints

Todos los endpoints están expuestos en el puerto `51300` (o a través del API Gateway en el puerto `50000` con el prefijo `/api/v1`).

| Método | Endpoint | Roles Requeridos | Descripción |
| :--- | :--- | :--- | :--- |
| **POST** | `/api/v1/booking-placements` | `ROLE_ADMIN` | Inicia la transacción SAGA para colocar una reserva. |
| **GET** | `/security/me` | Cualquiera | Retorna los claims y roles mapeados en el JWT actual. |

---

## 🗂️ Excepciones de Negocio Estandarizadas

El orquestador propaga excepciones específicas con códigos de estado alineados al error de origen:

1.  **`NoSeatsAvailableException`** (HTTP 400):
    *   **Título**: `"SAGA Failed by No Seats Available in Movie Service"`
    *   **Detalle**: `"No seats available for screening with ID: <id>"`
2.  **`ScreeningNotFoundException`** (HTTP 404):
    *   **Título**: `"SAGA Failed by Screening Not Found in Movie Service"`
3.  **`MovieNotFoundException`** (HTTP 404):
    *   **Título**: `"SAGA Failed by Movie Not Found in Movie Service"`
4.  **`BookingNotFoundException`** (HTTP 404):
    *   **Título**: `"SAGA Failed by Booking Not Found in Booking Service"`
5.  **`BookingStatusConflictException`** (HTTP 409):
    *   **Título**: `"SAGA Failed by Booking Status Conflict in Booking Service"`

---

## 🛡️ Resiliencia Intercambiable (Retry vs. Circuit Breaker)

El orquestador está diseñado para soportar estrategias de resiliencia intercambiables en tiempo de arranque de acuerdo al perfil activo de Spring:

*   **Perfil por Defecto**: Activa `RetryMovieServiceClient` utilizando `@Retry(name = "movieService")` de Resilience4j. Realiza reintentos automáticos configurados centralizadamente.
*   **Perfil `circuit-breaker`**: Activa `CircuitBreakerMovieServiceClient` utilizando `@CircuitBreaker(name = "movieService", fallbackMethod = "fallbackReserveSeat")`.

### Respuestas Inteligentes del Disyuntor (Fallback)
Cuando el perfil `circuit-breaker` está activo y ocurre una interrupción, el fallback intercepta la excepción lanzando `MovieServiceUnavailableException` con un mensaje descriptivo según el estado real del disyuntor:
1.  **Circuito Abierto (`CallNotPermittedException`)**: Retorna `503 Service Unavailable` con detalle `"El servicio de reserva no está disponible temporalmente (Circuito Abierto)."` (las llamadas al microservicio real son bloqueadas inmediatamente).
2.  **Fallo de Servicio General**: Retorna `503 Service Unavailable` con detalle `"El servicio de reserva no está disponible temporalmente (Fallo del Servicio)."` (el circuito sigue cerrado/medio abierto, se realizó la llamada y el microservicio falló).

---

## ⚙️ Tecnologías Utilizadas

*   **Spring Boot 3.4.3**
*   **Java 25**
*   **Spring Security & OAuth2 Resource Server**
*   **Eureka Discovery Client**
*   **Spring Cloud Config Client**
*   **Resilience4j (Retry & Circuit Breaker)**
