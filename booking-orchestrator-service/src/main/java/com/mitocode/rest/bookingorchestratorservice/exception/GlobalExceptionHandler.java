package com.mitocode.rest.bookingorchestratorservice.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.fasterxml.jackson.databind.ObjectMapper;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            org.springframework.web.bind.MethodArgumentNotValidException ex,
            HttpHeaders headers,
            org.springframework.http.HttpStatusCode status,
            WebRequest request) {

        var firstError = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Validation failed");

        var problem = ProblemDetail.forStatusAndDetail(status, firstError);
        problem.setTitle("Validation Failure");

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            org.springframework.http.converter.HttpMessageNotReadableException ex,
            HttpHeaders headers,
            org.springframework.http.HttpStatusCode status,
            WebRequest request) {

        String detail = "Invalid request payload";
        Throwable cause = ex.getCause();

        if (cause != null) {
            String rawMessage = cause.getMessage();
            if (rawMessage != null) {
                detail = rawMessage.split("\n")[0];
            }
        } else {
            detail = ex.getMessage().split(";")[0];
        }

        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle("Malformed Request Content");

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    protected ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = "Anónimo";
        String authorities = "[]";

        if (auth != null) {
            username = auth.getName();
            authorities = auth.getAuthorities().toString();
        }

        log.warn("Access Denied for request: {} | User: '{}' | Authorities: {} — Reason: {}",
                request.getDescription(false), username, authorities, ex.getMessage());

        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "No tiene permisos para acceder a este recurso.");
        problem.setTitle("Acceso Denegado");
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(SagaException.class)
    protected ResponseEntity<Object> handleSagaException(SagaException ex, WebRequest request) {
        log.error("SAGA execution failed: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        problemDetail.setTitle("SAGA Failed");
        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY, request);
    }

    @ExceptionHandler(MovieServiceUnavailableException.class)
    protected ResponseEntity<Object> handleMovieServiceUnavailable(MovieServiceUnavailableException ex, WebRequest request) {
        log.error("SAGA execution failed because movie service is unavailable: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        problemDetail.setTitle("SAGA Failed - Movie Service Unavailable (Circuit Breaker)");
        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.SERVICE_UNAVAILABLE, request);
    }

    @ExceptionHandler(NoSeatsAvailableException.class)
    protected ResponseEntity<Object> handleNoSeatsAvailable(NoSeatsAvailableException ex, WebRequest request) {
        log.error("SAGA execution failed due to lack of seats: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setTitle("SAGA Failed by No Seats Available in Movie Service");
        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(ScreeningNotFoundException.class)
    protected ResponseEntity<Object> handleScreeningNotFound(ScreeningNotFoundException ex, WebRequest request) {
        log.error("SAGA execution failed because screening was not found: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("SAGA Failed by Screening Not Found in Movie Service");
        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(MovieNotFoundException.class)
    protected ResponseEntity<Object> handleMovieNotFound(MovieNotFoundException ex, WebRequest request) {
        log.error("SAGA execution failed because movie was not found: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("SAGA Failed by Movie Not Found in Movie Service");
        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(BookingNotFoundException.class)
    protected ResponseEntity<Object> handleBookingNotFound(BookingNotFoundException ex, WebRequest request) {
        log.error("SAGA execution failed because booking was not found: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("SAGA Failed by Booking Not Found in Booking Service");
        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(BookingStatusConflictException.class)
    protected ResponseEntity<Object> handleBookingStatusConflict(BookingStatusConflictException ex, WebRequest request) {
        log.error("SAGA execution failed due to state conflict: {}", ex.getMessage(), ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("SAGA Failed by Booking Status Conflict in Booking Service");
        return handleExceptionInternal(ex, problemDetail, new HttpHeaders(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(org.springframework.web.client.HttpStatusCodeException.class)
    protected ResponseEntity<Object> handleHttpStatusCodeException(org.springframework.web.client.HttpStatusCodeException ex, WebRequest request) {
        log.error("Downstream HTTP error occurred: {}", ex.getMessage(), ex);

        String responseBody = ex.getResponseBodyAsString();
        String detail = "Error de comunicación con el servicio externo";
        String title = "Downstream Service Error";

        if (responseBody != null && !responseBody.trim().isEmpty()) {
            try {
                ProblemDetail bodyDetail = objectMapper.readValue(responseBody, ProblemDetail.class);
                if (bodyDetail.getDetail() != null) {
                    detail = bodyDetail.getDetail();
                }
                if (bodyDetail.getTitle() != null) {
                    title = "SAGA Failed by Downstream: " + bodyDetail.getTitle();
                }
            } catch (Exception e) {
                detail = responseBody;
            }
        }

        var problem = ProblemDetail.forStatusAndDetail(ex.getStatusCode(), detail);
        problem.setTitle(title);

        return handleExceptionInternal(ex, problem, new HttpHeaders(), ex.getStatusCode(), request);
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<Object> handleGeneric(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
        problem.setTitle("Internal Server Error");

        return handleExceptionInternal(ex, problem, new HttpHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }
}
