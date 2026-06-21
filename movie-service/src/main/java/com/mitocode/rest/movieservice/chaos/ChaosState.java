package com.mitocode.rest.movieservice.chaos;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ChaosState {

    public enum Mode {
        NONE, LATENCY, ERROR, ERROR_AFTER
    }

    private final AtomicReference<Mode> currentMode = new AtomicReference<>(Mode.NONE);
    private volatile long latencyMs = 0;
    private volatile double errorRate = 0.0;
    private volatile int failAfterAttempts = 0;
    private final AtomicInteger attemptCounter = new AtomicInteger(0);

    public void enableLatency(long ms) {
        this.latencyMs = ms;
        this.currentMode.set(Mode.LATENCY);
    }

    public void enableError(double rate) {
        this.errorRate = Math.max(0.0, Math.min(1.0, rate));
        this.currentMode.set(Mode.ERROR);
    }

    public void enableErrorAfter(int attempts) {
        this.failAfterAttempts = attempts;
        this.attemptCounter.set(0);
        this.currentMode.set(Mode.ERROR_AFTER);
    }

    public void reset() {
        this.currentMode.set(Mode.NONE);
        this.latencyMs = 0;
        this.errorRate = 0.0;
        this.failAfterAttempts = 0;
        this.attemptCounter.set(0);
    }

    public Mode getMode() {
        return currentMode.get();
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public double getErrorRate() {
        return errorRate;
    }

    public int getFailAfterAttempts() {
        return failAfterAttempts;
    }

    public boolean shouldFailThisAttempt() {
        int attempt = attemptCounter.incrementAndGet();
        return attempt <= failAfterAttempts;
    }
}
