package com.smartspace.exception;

import java.io.Serial;

/**
 * Exception thrown when an authentication or authorization check fails.
 *
 * <p>This exception is used in authentication flows (e.g., invalid credentials,
 * expired tokens) and authorization checks (e.g., insufficient permissions).
 * The {@link GlobalExceptionHandler} maps this to an HTTP 401 UNAUTHORIZED response.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
public class UnauthorizedException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new {@code UnauthorizedException} with the specified detail message.
     *
     * @param message the detail message explaining the authorization failure
     */
    public UnauthorizedException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code UnauthorizedException} with the specified detail message and cause.
     *
     * <p>This constructor is useful when wrapping lower-level exceptions (e.g.,
     * JWT parsing failures) while providing a user-friendly message.</p>
     *
     * @param message the detail message explaining the authorization failure
     * @param cause   the underlying cause of the authorization failure
     */
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
