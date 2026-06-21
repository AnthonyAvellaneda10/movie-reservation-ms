package com.mitocode.rest.movieservice.application.impl;

import com.mitocode.rest.movieservice.api.dto.ScreeningRequest;
import com.mitocode.rest.movieservice.api.dto.ScreeningResponse;
import com.mitocode.rest.movieservice.application.ScreeningService;
import com.mitocode.rest.movieservice.domain.MovieRepository;
import com.mitocode.rest.movieservice.domain.Screening;
import com.mitocode.rest.movieservice.domain.ScreeningRepository;
import com.mitocode.rest.movieservice.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ScreeningServiceImpl implements ScreeningService {

    private final ScreeningRepository repository;
    private final MovieRepository movieRepository;

    public ScreeningServiceImpl(ScreeningRepository repository, MovieRepository movieRepository) {
        this.repository = repository;
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional
    public ScreeningResponse create(ScreeningRequest request) {
        // Validar que la película asociada realmente exista
        if (!movieRepository.existsById(request.movieId())) {
            throw new ResourceNotFoundException("Movie", request.movieId());
        }

        var screening = Screening.create(
                request.movieId(),
                request.room(),
                request.showAt(),
                request.totalSeats()
        );
        var saved = repository.save(screening);
        return toResponse(saved);
    }

    @Override
    public List<ScreeningResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ScreeningResponse findById(UUID id) {
        return repository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Screening", id));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Screening", id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public ScreeningResponse reserve(UUID id) {
        var screening = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screening", id));

        screening.reserve(); // Lanza NoSeatsAvailableException si no hay capacidad
        var saved = repository.save(screening);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ScreeningResponse release(UUID id) {
        var screening = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screening", id));

        screening.release(); // Incrementa el asiento disponible
        var saved = repository.save(screening);
        return toResponse(saved);
    }

    private ScreeningResponse toResponse(Screening screening) {
        return new ScreeningResponse(
                screening.getId(),
                screening.getMovieId(),
                screening.getRoom(),
                screening.getShowAt(),
                screening.getTotalSeats(),
                screening.getAvailableSeats(),
                screening.isActive(),
                screening.getCreatedAt(),
                screening.getUpdatedAt()
        );
    }
}
