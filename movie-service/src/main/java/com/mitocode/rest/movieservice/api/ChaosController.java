package com.mitocode.rest.movieservice.api;

import com.mitocode.rest.movieservice.api.dto.ChaosErrorAfterRequest;
import com.mitocode.rest.movieservice.api.dto.ChaosErrorRequest;
import com.mitocode.rest.movieservice.api.dto.ChaosLatencyRequest;
import com.mitocode.rest.movieservice.chaos.ChaosService;
import com.mitocode.rest.movieservice.chaos.ChaosStatusResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chaos")
@Tag(name = "Chaos Testing", description = "Endpoints para inyectar fallos de resiliencia (Chaos Engineering)")
public class ChaosController {

    private final ChaosService chaosService;

    public ChaosController(ChaosService chaosService) {
        this.chaosService = chaosService;
    }

    @Operation(summary = "Obtener el estado actual del caos")
    @GetMapping
    public ResponseEntity<ChaosStatusResponse> status() {
        return ResponseEntity.ok(chaosService.getStatus());
    }

    @Operation(summary = "Activar latencia artificial")
    @PutMapping("/latency")
    public ResponseEntity<ChaosStatusResponse> enableLatency(@RequestBody ChaosLatencyRequest request) {
        chaosService.enableLatency(request.ms());
        return ResponseEntity.ok(chaosService.getStatus());
    }

    @Operation(summary = "Activar errores aleatorios")
    @PutMapping("/error")
    public ResponseEntity<ChaosStatusResponse> enableError(@RequestBody ChaosErrorRequest request) {
        chaosService.enableError(request.rate());
        return ResponseEntity.ok(chaosService.getStatus());
    }

    @Operation(summary = "Activar errores temporales (N intentos fallan, luego éxito)")
    @PutMapping("/error-after")
    public ResponseEntity<ChaosStatusResponse> enableErrorAfter(@RequestBody ChaosErrorAfterRequest request) {
        chaosService.enableErrorAfter(request.attempts());
        return ResponseEntity.ok(chaosService.getStatus());
    }

    @Operation(summary = "Desactivar todo el caos")
    @DeleteMapping
    public ResponseEntity<ChaosStatusResponse> reset() {
        chaosService.reset();
        return ResponseEntity.ok(chaosService.getStatus());
    }
}
