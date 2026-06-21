package com.mitocode.rest.movieservice.api;

import com.mitocode.rest.movieservice.api.dto.MovieRequest;
import com.mitocode.rest.movieservice.api.dto.MovieResponse;
import com.mitocode.rest.movieservice.api.dto.WelcomeResponse;
import com.mitocode.rest.movieservice.application.MovieService;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/movies")
public class MovieController implements MovieControllerDocs {

    private static final Logger log = LoggerFactory.getLogger(MovieController.class);

    private final MovieService movieService;

    @Value("${spring.application.name}")
    private String serviceName;

    @Value("${spring.boot.version:4.0.6}")
    private String springBootVersion;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/hello")
    public ResponseEntity<WelcomeResponse> hello(
            @RequestHeader(value = "X-Request-ID", required = false) String requestId
    ) {
        log.info("Received /movies/hello request with X-Request-ID: {}", requestId);

        return ResponseEntity.ok(new WelcomeResponse(
                serviceName,
                "0.0.1-SNAPSHOT",
                Runtime.version().toString(),
                springBootVersion,
                "Hello from Movie Service! Spring Boot 4 + Java 25 running successfully."
        ));
    }

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest request) {
        log.info("Creating movie: {}", request.title());
        var response = movieService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MovieResponse>> findAll() {
        log.info("Fetching all movies");
        return ResponseEntity.ok(movieService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> findById(@PathVariable UUID id) {
        log.info("Fetching movie with id: {}", id);
        return ResponseEntity.ok(movieService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody MovieRequest request
    ) {
        log.info("Updating movie with id: {}", id);
        return ResponseEntity.ok(movieService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Deleting movie with id: {}", id);
        movieService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<MovieResponse> activate(@PathVariable UUID id) {
        log.info("Activating movie with id: {}", id);
        return ResponseEntity.ok(movieService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<MovieResponse> deactivate(@PathVariable UUID id) {
        log.info("Deactivating movie with id: {}", id);
        return ResponseEntity.ok(movieService.deactivate(id));
    }
}
