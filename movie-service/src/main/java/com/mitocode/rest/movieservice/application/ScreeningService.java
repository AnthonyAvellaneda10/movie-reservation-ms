package com.mitocode.rest.movieservice.application;

import com.mitocode.rest.movieservice.api.dto.ScreeningRequest;
import com.mitocode.rest.movieservice.api.dto.ScreeningResponse;

import java.util.List;
import java.util.UUID;

public interface ScreeningService {

    ScreeningResponse create(ScreeningRequest request);

    List<ScreeningResponse> findAll();

    ScreeningResponse findById(UUID id);

    void delete(UUID id);

    ScreeningResponse reserve(UUID id);

    ScreeningResponse release(UUID id);
}
