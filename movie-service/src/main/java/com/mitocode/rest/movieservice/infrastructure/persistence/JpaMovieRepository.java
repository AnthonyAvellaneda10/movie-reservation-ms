package com.mitocode.rest.movieservice.infrastructure.persistence;

import com.mitocode.rest.movieservice.domain.Movie;
import com.mitocode.rest.movieservice.domain.MovieRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface JpaMovieRepository extends JpaRepository<Movie, UUID>, MovieRepository {
}
