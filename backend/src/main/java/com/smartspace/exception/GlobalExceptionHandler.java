package com.smartspace.exception;

import com.smartspace.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Global exception handler for the SmartSpace application.
 *
 * <p>Intercepts exceptions thrown by controllers and services, converts them
 * into standardized {@link ApiResponse} error payloads, and returns appropriate
 * HTTP status codes. All errors are logged for observability.</p>
 *
 * <p>Handles the following exception types:</p>
 * <ul>
 *   <li>{@link ResourceNotFoundException} → 404 NOT_FOUND</li>
 *   <li>{@link DuplicateResourceException} → 409 CONFLICT</li>
 *   <li>{@link UnauthorizedException} → 401 UNAUTHORIZED</li>
 *   <li>{@link MethodArgumentNotValidException} → 400 BAD_REQUEST (validation errors)</li>
 *   <li>{@link Exception} → 500 INTERNAL_SERVER_ERROR (catch-all)</li>
 * </ul>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.smartspace")
public class GlobalExceptionHandler {

    /**
     * Handles {@link ResourceNotFoundException} when a requested entity is not found.
     *
     * @param ex the exception containing the not-found details
     * @return a 404 response with an error message
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.error("Resource not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handles {@link DuplicateResourceException} when a uniqueness constraint is violated.
     *
     * @param ex the exception containing the conflict details
     * @return a 409 response with an error message
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<?>> handleDuplicateResourceException(DuplicateResourceException ex) {
        log.error("Duplicate resource: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handles {@link UnauthorizedException} when authentication or authorization fails.
     *
     * @param ex the exception containing the authorization failure details
     * @return a 401 response with an error message
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<?>> handleUnauthorizedException(UnauthorizedException ex) {
        log.error("Unauthorized access: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Handles {@link MethodArgumentNotValidException} for Jakarta Bean Validation failures.
     *
     * <p>Extracts all field-level validation errors and combines them into a single
     * comma-separated message for a concise error response.</p>
     *
     * @param ex the exception containing binding/validation results
     * @return a 400 response with aggregated validation error messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationException(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.error("Validation failed: {}", errorMessage);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(errorMessage));
    }

    /**
     * Catch-all handler for any unhandled exceptions.
     *
     * <p>Logs the full stack trace for debugging purposes and returns a generic
     * error message to the client to avoid leaking internal implementation details.</p>
     *
     * @param ex the unhandled exception
     * @return a 500 response with a generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGenericException(Exception ex) {
        log.error("An unexpected error occurred: ", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred"));
    }
}
