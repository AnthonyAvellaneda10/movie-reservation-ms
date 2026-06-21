package com.mitocode.ecommerce.notification.chaos;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Estado de caos del consumer Kafka en notification-service.
 *
 * Permite simular fallos en el procesamiento de mensajes Kafka para demostrar
 * en clase el comportamiento de {@code @RetryableTopic} y el Dead Letter Topic.
 *
 * Modos disponibles:
 *   NONE          → comportamiento normal
 *   FAIL_FIRST_N  → falla los primeros N intentos, luego procesa correctamente
 *                   (demuestra: reintento → éxito al N+1)
 *   ALWAYS_FAIL   → siempre lanza excepción
 *                   (demuestra: reintentos agotados → mensaje pasa al DLT)
 */
@Component
public class KafkaChaosState {

    public enum Mode { NONE, FAIL_FIRST_N, ALWAYS_FAIL }

    private final AtomicReference<Mode> currentMode = new AtomicReference<>(Mode.NONE);
    private volatile int failFirstN = 0;
    private final AtomicInteger attemptCounter = new AtomicInteger(0);

    public void enableFailFirstN(int n) {
        this.failFirstN = n;
        this.attemptCounter.set(0);
        this.currentMode.set(Mode.FAIL_FIRST_N);
    }

    public void enableAlwaysFail() {
        this.currentMode.set(Mode.ALWAYS_FAIL);
    }

    public void reset() {
        this.currentMode.set(Mode.NONE);
        this.failFirstN = 0;
        this.attemptCounter.set(0);
    }

    /**
     * Para el modo FAIL_FIRST_N: determina si este intento debe fallar.
     * Incrementa el contador de intentos — NO idempotente, llamar una vez por mensaje.
     */
    public boolean shouldFailThisAttempt() {
        return attemptCounter.incrementAndGet() <= failFirstN;
    }

    public Mode getMode() { return currentMode.get(); }
    public int getFailFirstN() { return failFirstN; }
    public int getAttemptCount() { return attemptCounter.get(); }
}
