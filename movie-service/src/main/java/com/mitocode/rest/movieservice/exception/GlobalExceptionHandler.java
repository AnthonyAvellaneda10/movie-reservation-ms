package com.mitocode.rest.movieservice.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    protected ResponseEntity<Object> handleResourceNotFound(
            ResourceNotFoundException ex, WebRequest request) {

        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Resource Not Found");

        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(NoSeatsAvailableException.class)
    protected ResponseEntity<Object> handleNoSeatsAvailable(
            NoSeatsAvailableException ex, WebRequest request) {

        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        problem.setTitle("No Seats Available");

        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY, request);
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
                String singleLineMessage = rawMessage.replace("\r", "").replace("\n", " ");

                // Pattern to capture enum class type, invalid value, and accepted constants
                java.util.regex.Pattern enumPattern = java.util.regex.Pattern.compile(
                        "Cannot deserialize value of type `(?:.*\\.)?([^`]+)` from String \"([^\"]+)\": not one of the values accepted for Enum class: \\[([^\\]]*)\\]"
                );
                java.util.regex.Matcher enumMatcher = enumPattern.matcher(singleLineMessage);

                if (enumMatcher.find()) {
                    String className = enumMatcher.group(1);
                    String invalidValue = enumMatcher.group(2);
                    String acceptedValues = enumMatcher.group(3);

                    // Pattern to capture the exact field name from the Jackson path reference chain
                    java.util.regex.Pattern fieldPattern = java.util.regex.Pattern.compile(
                            "\\(through reference chain: .*\\[\"([^\"]+)\"\\]\\)"
                    );
                    java.util.regex.Matcher fieldMatcher = fieldPattern.matcher(singleLineMessage);
                    String fieldName = fieldMatcher.find() ? fieldMatcher.group(1) : className.toLowerCase();

                    detail = String.format("Invalid value '%s' for field '%s'. Accepted values are: [%s]",
                            invalidValue, fieldName, acceptedValues);
                } else {
                    detail = rawMessage.split("\n")[0];
                    if (detail.contains("com.mitocode.rest.")) {
                        detail = detail.replaceAll("com\\.mitocode\\.rest\\.[a-zA-Z0-9\\.]+", "");
                    }
                }
            }
        } else {
            detail = ex.getMessage().split(";")[0];
        }

        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle("Malformed Request Content");

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<Object> handleGeneric(Exception ex, WebRequest request) {
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred: " + ex.getMessage());
        problem.setTitle("Internal Server Error");

        return handleExceptionInternal(ex, problem, new HttpHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }
}
