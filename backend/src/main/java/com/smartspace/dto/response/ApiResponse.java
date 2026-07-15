package com.smartspace.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper for consistent REST API responses.
 *
 * <p>Provides a uniform response structure across all endpoints with:
 * <ul>
 *   <li>{@code success} — indicates whether the operation succeeded</li>
 *   <li>{@code message} — human-readable status message</li>
 *   <li>{@code data} — the response payload (generic type)</li>
 *   <li>{@code timestamp} — when the response was generated</li>
 * </ul>
 * </p>
 *
 * <p>Use the static factory methods {@link #success(String, Object)} and
 * {@link #error(String)} for convenient construction.</p>
 *
 * @param <T> the type of the response payload
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * Indicates whether the API operation was successful.
     */
    private boolean success;

    /**
     * Human-readable message describing the result of the operation.
     */
    private String message;

    /**
     * The response payload. {@code null} for error responses or
     * operations that don't return data.
     */
    private T data;

    /**
     * Timestamp indicating when this response was generated.
     * Automatically set to the current date-time.
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Creates a successful API response with a message and data payload.
     *
     * @param message human-readable success message
     * @param data    the response payload
     * @param <T>     the type of the payload
     * @return a new {@code ApiResponse} indicating success
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Creates a successful API response with a data payload and default message.
     *
     * @param data    the response payload
     * @param <T>     the type of the payload
     * @return a new {@code ApiResponse} indicating success
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message("Success")
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Creates an error API response with a descriptive message.
     *
     * @param message human-readable error message
     * @param <T>     the type parameter (typically inferred as {@code Void} or {@code Object})
     * @return a new {@code ApiResponse} indicating failure
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
