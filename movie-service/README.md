# 🎬 Movie Service

El microservicio **Movie Service** forma parte del *Sistema de Reserva de Cine*. Su responsabilidad principal es gestionar el catálogo de películas y la programación de funciones (screenings), incluyendo la regla de negocio para la reserva y liberación de asientos.

Desarrollado bajo los principios de **Arquitectura Hexagonal**, **Domain-Driven Design (DDD)** y optimizado para **Java 25** y **Spring Boot 4.0.6**.

---

## 🛠️ Tecnologías y Características
*   **Java 25** (usando características modernas como Records con validación compacta).
*   **Spring Boot 4.0.6**.
*   **Spring Data JPA** (Persistencia relacional).
*   **PostgreSQL** (Puerto `5434` en desarrollo para evitar colisiones).
*   **Flyway Migrations** (Control de versiones del esquema de base de datos).
*   **Spring Security (OAuth2 Resource Server)** (Validación de tokens JWT expuestos por el servicio de identidad).
*   **SpringDoc OpenAPI 3** (Documentación interactiva de la API vía Swagger UI).

---

## 📐 Arquitectura del Software
El microservicio está estructurado siguiendo un diseño hexagonal para desacoplar el núcleo de negocio de las tecnologías e infraestructuras externas:

```
com.mitocode.rest.movieservice
├── domain          # Capa de Dominio (Modelos ricos, puertos de repositorio, excepciones de dominio)
├── application     # Capa de Aplicación (Casos de uso/servicios, lógica transaccional)
├── api             # Capa de Entrada (REST Controllers y DTOs utilizando Java Records)
├── exception       # Manejador global de errores (Respuestas RFC 7807 ProblemDetail)
└── infrastructure  # Capa de Salida (Configuraciones de Seguridad, JPA, OpenAPI y adaptadores)
```

---

## 🚀 API Endpoints

### Películas (Movies)
*   `GET /api/v1/movies` - Listar todas las películas. *(Requiere JWT)*
*   `GET /api/v1/movies/{id}` - Obtener detalles de una película. *(Requiere JWT)*
*   `POST /api/v1/movies` - Registrar una nueva película. *(Requiere JWT)*
*   `PUT /api/v1/movies/{id}` - Actualizar datos de una película. *(Requiere JWT)*
*   `DELETE /api/v1/movies/{id}` - Eliminar una película. *(Requiere JWT)*
*   `PATCH /api/v1/movies/{id}/activate` - Activar película. *(Requiere JWT)*
*   `PATCH /api/v1/movies/{id}/deactivate` - Desactivar película. *(Requiere JWT)*
*   `GET /api/v1/movies/hello` - Diagnóstico de servicio. *(Público)*

### Funciones y Asientos (Screenings)
*   `GET /api/v1/screenings` - Listar todas las funciones. *(Requiere JWT)*
*   `GET /api/v1/screenings/{id}` - Obtener detalles de una función. *(Requiere JWT)*
*   `POST /api/v1/screenings` - Programar una nueva función. *(Requiere JWT)*
*   `DELETE /api/v1/screenings/{id}` - Cancelar/eliminar una función. *(Requiere JWT)*
*   `PATCH /api/v1/screenings/{id}/reserve` - Reservar 1 asiento (decrementa disponible). *(Requiere JWT)*
*   `PATCH /api/v1/screenings/{id}/release` - Liberar 1 asiento (incrementa disponible - compensador SAGA). *(Requiere JWT)*

### Ingeniería de Caos (Chaos Engineering)
Endpoints públicos expuestos para simular fallos e inyectar latencia en las llamadas de reserva:
*   `PUT /api/v1/chaos/error` - Inyecta una tasa de error constante. *(Ej: `{"rate": 1.0}` para fallar siempre con 500, `{"rate": 0.5}` para fallar el 50% de las veces).*
*   `PUT /api/v1/chaos/error-after` - Inyecta errores que se limpian tras un número determinado de intentos fallidos. *(Ej: `{"attempts": 2}` fallará 2 veces y funcionará en la 3era, ideal para probar la resiliencia `@Retry`).*
*   `PUT /api/v1/chaos/latency` - Inyecta latencia fija (en milisegundos) en la reserva. *(Ej: `{"durationMs": 3000}`).*
*   `DELETE /api/v1/chaos` - Limpia todo el caos configurado y restablece el servicio al estado normal.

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
    Navega en tu navegador a: [http://localhost:51100/api/v1/swagger-ui.html](http://localhost:51100/api/v1/swagger-ui.html)
