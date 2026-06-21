# 🎟️ Booking Service

El microservicio **Booking Service** forma parte del *Sistema de Reserva de Cine*. Su responsabilidad principal es gestionar el ciclo de vida de las reservas de funciones de cine, coordinando flujos de negocio complejos mediante la orquestación del patrón SAGA (reserva de asientos en `movie-service` y cobro en la pasarela de pagos).

Desarrollado bajo los principios de **Arquitectura Hexagonal**, **Domain-Driven Design (DDD)** y optimizado para **Java 25** y **Spring Boot 4.0.6**.

---

## 🛠️ Tecnologías y Características
*   **Java 25** (usando características modernas como Records para DTOs y validación compacta).
*   **Spring Boot 4.0.6**.
*   **Spring Data JPA** (Persistencia relacional).
*   **PostgreSQL** (Puerto `5434` en desarrollo para evitar colisiones).
*   **Flyway Migrations** (Control de versiones del esquema de base de datos con restricciones CHECK para enums y datos semilla).
*   **Spring Security (OAuth2 Resource Server)** (Validación de tokens JWT expuestos por el servicio de identidad).
*   **SpringDoc OpenAPI 3** (Documentación interactiva de la API vía Swagger UI con soporte para autenticación Bearer JWT).
*   **Spring Boot Actuator** (Endpoints `/health` e `/info` configurados a nivel raíz con metadatos personalizados del servicio).

---

## 📐 Arquitectura del Software
El microservicio está estructurado siguiendo un diseño hexagonal para desacoblar el núcleo de negocio de las tecnologías e infraestructuras externas:

```
com.mitocode.rest.bookingservice
├── domain          # Capa de Dominio (Entidad rica Booking, enums de estado, puertos de repositorio)
├── application     # Capa de Aplicación (Casos de uso/servicios, interfaces de servicios)
├── api             # Capa de Entrada (REST Controllers y DTOs estructurados)
├── exception       # Manejador global de errores (Respuestas RFC 7807 ProblemDetail)
└── infrastructure  # Capa de Salida (Configuraciones de Seguridad, JPA, OpenAPI y adaptadores)
```

---

## 🚀 API Endpoints

### Reservas (Bookings)
*   `GET /bookings/{id}` - Obtener detalles de una reserva por su ID (UUID). *(Requiere JWT)*
*   `POST /bookings` - Crear una nueva reserva (flujo SAGA). *(Requiere JWT)*
*   `PATCH /bookings/{id}/cancel` - Cancelar reserva (flujo SAGA de compensación). *(Requiere JWT)*

### Diagnóstico y Documentación
*   `GET /actuator/health` - Estado de salud del servicio (UP/DOWN). *(Público)*
*   `GET /actuator/info` - Información del servicio (nombre, versión, descripción). *(Público)*
*   `GET /swagger-ui.html` - Interfaz interactiva de Swagger UI. *(Público)*

---

## 📦 Ejecución y Pruebas Locales

1.  **Iniciar Base de Datos**: Asegúrate de levantar el contenedor de PostgreSQL en el puerto `5434`:
    ```bash
    docker compose -f ../docker/docker-compose.yml up -d postgres-ms pgadmin
    ```
2.  **Lanzar el Microservicio**:
    ```bash
    mvn spring-boot:run
    ```
3.  **Acceder a Swagger UI**:
    Navega en tu navegador a: [http://localhost:51200/swagger-ui.html](http://localhost:51200/swagger-ui.html)
