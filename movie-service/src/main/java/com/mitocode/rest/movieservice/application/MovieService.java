package com.mitocode.rest.movieservice.application;

import com.mitocode.rest.movieservice.api.dto.MovieRequest;
import com.mitocode.rest.movieservice.api.dto.MovieResponse;

import java.util.List;
import java.util.UUID;

public interface MovieService {

    MovieResponse create(MovieRequest request);

    List<MovieResponse> findAll();

    MovieResponse findById(UUID id);

    MovieResponse update(UUID id, MovieRequest request);

    void delete(UUID id);

    MovieResponse activate(UUID id);

    MovieResponse deactivate(UUID id);
}
