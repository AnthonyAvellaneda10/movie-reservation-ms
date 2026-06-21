package com.mitocode.ecommerce.notification.chaos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Servicio de caos para el consumer Kafka — SRP: encapsula la lógica de caos.
 *
 * El consumer ({@link com.mitocode.ecommerce.notification.infraestructure.kafka.BookingEventConsumer})
 * delega aquí la aplicación del caos. El controlador HTTP delega aquí la gestión del estado.
 */
@Service
public class KafkaChaosService {

    private static final Logger log = LoggerFactory.getLogger(KafkaChaosService.class);

    private final KafkaChaosState state;

    public KafkaChaosService(KafkaChaosState state) {
        this.state = state;
    }

    /**
     * Lanza una excepción si el modo de caos activo lo indica.
     * Llamar al inicio del método {@code @KafkaListener}.
     *
     * @throws RuntimeException si el caos está activo para este intento
     */
    public void throwIfEnabled() {
        switch (state.getMode()) {
            case ALWAYS_FAIL -> {
                log.warn("[CHAOS] Fallo forzado — mensaje irá a retry o DLT");
                throw new RuntimeException("[CHAOS] Fallo simulado — siempre falla");
            }
            case FAIL_FIRST_N -> {
                if (state.shouldFailThisAttempt()) {
                    log.warn("[CHAOS] Fallo forzado — intento {}/{}", state.getAttemptCount(), state.getFailFirstN());
                    throw new RuntimeException("[CHAOS] Fallo simulado — intento " + state.getAttemptCount());
                }
                log.info("[CHAOS] Intento pasó — chaos superado tras {} fallos", state.getFailFirstN());
            }
            case NONE -> { /* comportamiento normal */ }
        }
    }

    public void enableFailFirstN(int n) {
        log.warn("[CHAOS] Activando FAIL_FIRST_N: los primeros {} intentos fallarán", n);
        state.enableFailFirstN(n);
    }

    public void enableAlwaysFail() {
        log.warn("[CHAOS] Activando ALWAYS_FAIL: todos los intentos fallarán → DLT");
        state.enableAlwaysFail();
    }

    public void reset() {
        log.info("[CHAOS] Reset — volviendo al comportamiento normal");
        state.reset();
    }

    public KafkaChaosStatusResponse getStatus() {
        String description = switch (state.getMode()) {
            case NONE -> "Normal — sin caos activo";
            case FAIL_FIRST_N -> "Falla los primeros %d intentos, luego procesa (demuestra retry → éxito)"
                    .formatted(state.getFailFirstN());
            case ALWAYS_FAIL -> "Siempre falla (demuestra retry agotado → DLT)";
        };
        return new KafkaChaosStatusResponse(state.getMode().name(), state.getFailFirstN(), description);
    }
}
