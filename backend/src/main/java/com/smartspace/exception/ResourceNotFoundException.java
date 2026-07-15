package com.smartspace.exception;

import java.io.Serial;

/**
 * Exception thrown when a requested resource cannot be found in the system.
 *
 * <p>This exception is typically used in service-layer operations when a
 * lookup by ID, email, or other identifier yields no matching document.
 * The {@link GlobalExceptionHandler} maps this to an HTTP 404 NOT_FOUND response.</p>
 *
 * <p>Supports two construction patterns:</p>
 * <ul>
 *   <li>Structured: {@code new ResourceNotFoundException("User", "email", "john@example.com")}
 *       produces "User not found with email: john@example.com"</li>
 *   <li>Simple: {@code new ResourceNotFoundException("Custom message")}</li>
 * </ul>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
public class ResourceNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The name of the resource that was not found (e.g., "User", "FloorPlanTemplate").
     */
    private final String resourceName;

    /**
     * The field used for the lookup (e.g., "id", "email").
     */
    private final String fieldName;

    /**
     * The value that was searched for (e.g., "abc123", "john@example.com").
     */
    private final String fieldValue;

    /**
     * Constructs a new {@code ResourceNotFoundException} with a structured message.
     *
     * <p>Generates a message in the format:
     * {@code "{resourceName} not found with {fieldName}: {fieldValue}"}</p>
     *
     * @param resourceName the name of the resource type (e.g., "User")
     * @param fieldName    the field used for lookup (e.g., "id")
     * @param fieldValue   the value that was not found (e.g., "abc123")
     */
    public ResourceNotFoundException(String resourceName, String fieldName, String fieldValue) {
        super(String.format("%s not found with %s: %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Constructs a new {@code ResourceNotFoundException} with a custom message.
     *
     * @param message the detail message
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }

    /**
     * Returns the name of the resource that was not found.
     *
     * @return the resource name, or {@code null} if constructed with the simple constructor
     */
    public String getResourceName() {
        return resourceName;
    }

    /**
     * Returns the field name used for the lookup.
     *
     * @return the field name, or {@code null} if constructed with the simple constructor
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * Returns the value that was searched for.
     *
     * @return the field value, or {@code null} if constructed with the simple constructor
     */
    public String getFieldValue() {
        return fieldValue;
    }
}
