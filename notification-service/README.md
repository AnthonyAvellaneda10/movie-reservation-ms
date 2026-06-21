# ✉️ Notification Service (Servicio de Notificaciones)

El microservicio **Notification Service** es el encargado de procesar el envío de notificaciones y confirmaciones de forma totalmente asíncrona y desacoplada mediante **Kafka**.

Desarrollado bajo los principios de **Arquitectura Orientada a Eventos (EDA)** y optimizado para **Java 25** y **Spring Boot 4.0.3**.

---

## 🛠️ Tecnologías y Características

*   **Java 25** e **Spring Boot 4.0.3**.
*   **Apache Kafka**: Consumo de eventos de reservas desde el broker de mensajería.
*   **Resiliencia de Consumidores**: `@RetryableTopic` para reintentos no bloqueantes con backoff exponencial y `@DltHandler` para capturar fallos terminales.
*   **Kafka Chaos Engineering**: Mecanismo integrado (`KafkaChaosService`) para inyectar fallos deterministas en los consumidores mediante HTTP REST y validar las políticas de retry/DLT.
*   **Eureka Discovery Client**: Registro automático en el Discovery Service.
*   **Spring Cloud Config Client**: Carga dinámica de propiedades desde el servidor centralizado.

---

## 📐 Arquitectura de Resiliencia del Consumidor

Cuando un mensaje llega al topic principal `bookings.completed`, el servicio intenta procesarlo. Si ocurre un fallo:

1.  **Intento Original**: Falla en `bookings.completed`.
2.  **Primer Reintento**: Spring Kafka reenvía el mensaje al topic `bookings.completed-retry-0` tras esperar el tiempo de backoff.
3.  **Segundo Reintento**: Si vuelve a fallar, se reenvía a `bookings.completed-retry-1`.
4.  **Dead Letter Topic (DLT)**: Al agotar los reintentos permitidos, el mensaje se envía al topic de descarte `bookings.completed-dlt` donde es interceptado por el `@DltHandler` para auditoría y registro.

---

## 🔌 API Endpoints (Control de Caos)

El servicio corre en el puerto `50600` (con context-path `/api/v1`). Expone endpoints para simular fallos en tiempo de ejecución:

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| **POST** | `/api/v1/kafka-chaos/always-fail` | Configura el consumidor para que falle siempre (fuerza el flujo directo al DLT). |
| **POST** | `/api/v1/kafka-chaos/fail-first-n/{n}` | Configura el consumidor para que falle las primeras `N` veces y luego se recupere (prueba de reintentos exitosos). |
| **POST** | `/api/v1/kafka-chaos/reset` | Restablece el servicio al comportamiento normal (cero fallos). |
| **POST** | `/api/v1/notifications` | Endpoint síncrono HTTP REST para envío manual de notificaciones (simulación/pruebas directas). |

---

## 📦 Ejecución y Pruebas Locales

1.  **Iniciar Infraestructura**: Levanta la base de datos PostgreSQL, Kafka y el panel de control de Kafka UI en Docker:
    ```bash
    make infra-up
    ```
2.  **Lanzar el Microservicio**:
    Asegúrate de tener corriendo Eureka Server y Config Server, e inicia el servicio desde tu IDE o consola:
    ```bash
    mvn spring-boot:run
    ```
3.  **Monitorear en Tiempo Real**:
    Accede a **Kafka UI** ([http://localhost:9000](http://localhost:9000)) para ver los mensajes fluir por los topics de retry y DLT.
