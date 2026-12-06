package com.devsage.backend.exception;

import com.devsage.backend.dto.response.ErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.devsage.backend.exception.GitHubRateLimitException;
import org.springframework.http.HttpHeaders;

import java.time.Instant;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message
    ) {
        ErrorResponse error = new ErrorResponse(
                status.value(),
                message,
                Instant.now()
        );

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmail(
            EmailAlreadyExistsException exception
    ) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException exception
    ) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("Invalid request");

        return buildErrorResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(
            InvalidCredentialsException exception
    ) {
        return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        HttpStatus status = Objects.equals(
                exception.getMessage(),
                "User not found"
        ) ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;

        return buildErrorResponse(status, exception.getMessage());
    }

    @ExceptionHandler(RepositoryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRepositoryNotFound(
            RepositoryNotFoundException exception
    ) {
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(GitHubRepositoryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleGitHubRepositoryNotFound(
            GitHubRepositoryNotFoundException exception
    ) {
        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(Exception.class)
public ResponseEntity<ErrorResponse> handleUnexpectedException(
        Exception exception
) {
    logger.error("Unexpected error occurred while processing request", exception);

    return buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
    );
}
@ExceptionHandler(GitHubRateLimitException.class)
public ResponseEntity<ErrorResponse> handleGitHubRateLimit(
        GitHubRateLimitException exception
) {
    HttpHeaders headers = new HttpHeaders();

    if (exception.getRetryAfter() != null
            && !exception.getRetryAfter().isBlank()) {
        headers.set(HttpHeaders.RETRY_AFTER, exception.getRetryAfter());
    }

    return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .headers(headers)
            .body(new ErrorResponse(
                    HttpStatus.SERVICE_UNAVAILABLE.value(),
                    exception.getMessage(),
                    Instant.now()
            ));
}
}