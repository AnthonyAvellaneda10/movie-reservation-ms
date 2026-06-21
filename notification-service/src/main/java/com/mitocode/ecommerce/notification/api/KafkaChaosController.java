package com.mitocode.ecommerce.notification.api;

import com.mitocode.ecommerce.notification.chaos.KafkaChaosService;
import com.mitocode.ecommerce.notification.chaos.KafkaChaosStatusResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para gestionar el caos del consumer Kafka.
 *
 * Permite simular fallos en el procesamiento de mensajes para demostrar
 * en clase cómo funciona {@code @RetryableTopic} y el Dead Letter Topic (DLT).
 *
 * Endpoints:
 *   GET    /kafka-chaos                              → estado actual
 *   PUT    /kafka-chaos/fail-first?attempts=2        → falla N veces → retry → éxito
 *   PUT    /kafka-chaos/always-fail                  → siempre falla → retry → DLT
 *   DELETE /kafka-chaos                              → reset
 *
 * ─── DEMO: Retry → Éxito ──────────────────────────────────────────────────
 *   1. PUT /kafka-chaos/fail-first?attempts=2
 *      → Los 2 primeros intentos lanzarán excepción
 *   2. POST /api/v1/order-placements (orquestador)
 *      → SAGA completa → evento en orders.completed
 *   3. Observar en logs del notification-service:
 *      Intento 1 → [CHAOS] Fallo forzado                   (topic orders.completed)
 *      Intento 2 → [CHAOS] Fallo forzado                   (topic orders.completed-retry-0)
 *      Intento 3 → Notificación async → orderId: xxx...    (topic orders.completed-retry-1)
 *   4. DELETE /kafka-chaos
 *
 * ─── DEMO: Retry → DLT ────────────────────────────────────────────────────
 *   1. PUT /kafka-chaos/always-fail
 *      → Todos los intentos lanzarán excepción
 *   2. POST /api/v1/order-placements (orquestador)
 *      → SAGA completa → evento en orders.completed
 *   3. Observar en logs del notification-service:
 *      Intento 1 → [CHAOS] Fallo forzado    (orders.completed)
 *      Intento 2 → [CHAOS] Fallo forzado    (orders.completed-retry-0)
 *      Intento 3 → [CHAOS] Fallo forzado    (orders.completed-retry-1)
 *      → DLT: "DLT — notificación no entregada, orderId: xxx"
 *   4. Verificar en Kafka UI: mensaje en orders.completed.DLT
 *   5. DELETE /kafka-chaos
 *
 * Base path /api/v1 viene del context-path configurado en application.yml.
 */
@RestController
@RequestMapping("/kafka-chaos")
public class KafkaChaosController {

    private final KafkaChaosService chaosService;

    public KafkaChaosController(KafkaChaosService chaosService) {
        this.chaosService = chaosService;
    }

    @GetMapping
    public ResponseEntity<KafkaChaosStatusResponse> status() {
        return ResponseEntity.ok(chaosService.getStatus());
    }

    /**
     * Activa el modo FAIL_FIRST_N: los primeros {@code attempts} intentos fallan.
     *
     * <p>Con la configuración actual de {@code @RetryableTopic(attempts="3")},
     * hay un máximo de 3 intentos (1 original + 2 reintentos). Para observar
     * retry → éxito usa {@code attempts=2}. Para retry → DLT usa {@code attempts=3+}.</p>
     *
     * @param attempts número de intentos que fallarán (1-based)
     */
    @PutMapping("/fail-first")
    public ResponseEntity<KafkaChaosStatusResponse> failFirst(@RequestParam int attempts) {
        chaosService.enableFailFirstN(attempts);
        return ResponseEntity.ok(chaosService.getStatus());
    }

    /**
     * Activa el modo ALWAYS_FAIL: todos los intentos lanzan excepción.
     * El mensaje agota los reintentos y va al DLT ({@code orders.completed.DLT}).
     */
    @PutMapping("/always-fail")
    public ResponseEntity<KafkaChaosStatusResponse> alwaysFail() {
        chaosService.enableAlwaysFail();
        return ResponseEntity.ok(chaosService.getStatus());
    }

    /** Resetea el caos — vuelve al comportamiento normal. */
    @DeleteMapping
    public ResponseEntity<KafkaChaosStatusResponse> reset() {
        chaosService.reset();
        return ResponseEntity.ok(chaosService.getStatus());
    }
}
