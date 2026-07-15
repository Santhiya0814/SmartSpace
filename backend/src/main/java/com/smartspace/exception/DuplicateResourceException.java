package com.smartspace.exception;

import java.io.Serial;

/**
 * Exception thrown when attempting to create a resource that already exists.
 *
 * <p>This exception is typically used in service-layer operations when a
 * uniqueness constraint is violated — for example, registering a user with
 * an email that is already in use. The {@link GlobalExceptionHandler} maps
 * this to an HTTP 409 CONFLICT response.</p>
 *
 * <p>Construction pattern:
 * {@code new DuplicateResourceException("User", "email", "john@example.com")}
 * produces "User already exists with email: john@example.com"</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
public class DuplicateResourceException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The name of the resource that already exists (e.g., "User", "Admin").
     */
    private final String resourceName;

    /**
     * The field that caused the conflict (e.g., "email").
     */
    private final String fieldName;

    /**
     * The duplicate value (e.g., "john@example.com").
     */
    private final String fieldValue;

    /**
     * Constructs a new {@code DuplicateResourceException} with a structured message.
     *
     * <p>Generates a message in the format:
     * {@code "{resourceName} already exists with {fieldName}: {fieldValue}"}</p>
     *
     * @param resourceName the name of the resource type (e.g., "User")
     * @param fieldName    the field that caused the duplicate (e.g., "email")
     * @param fieldValue   the duplicate value (e.g., "john@example.com")
     */
    public DuplicateResourceException(String resourceName, String fieldName, String fieldValue) {
        super(String.format("%s already exists with %s: %s", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Returns the name of the resource that already exists.
     *
     * @return the resource name
     */
    public String getResourceName() {
        return resourceName;
    }

    /**
     * Returns the field name that caused the conflict.
     *
     * @return the field name
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * Returns the duplicate value that caused the conflict.
     *
     * @return the field value
     */
    public String getFieldValue() {
        return fieldValue;
    }
}
