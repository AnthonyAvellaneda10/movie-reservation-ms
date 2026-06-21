package com.mitocode.rest.movieservice.infrastructure.persistence;

import com.mitocode.rest.movieservice.domain.Screening;
import com.mitocode.rest.movieservice.domain.ScreeningRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface JpaScreeningRepository extends JpaRepository<Screening, UUID>, ScreeningRepository {
}
