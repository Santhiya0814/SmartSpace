package com.smartspace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for user profile information.
 *
 * <p>Provides a safe projection of user data that excludes sensitive
 * fields such as the password hash. Used for profile viewing and
 * management endpoints.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {

    /**
     * Unique user identifier.
     */
    private String id;

    /**
     * Full name of the user.
     */
    private String name;

    /**
     * Registered email address.
     */
    private String email;

    /**
     * Phone number, if provided.
     */
    private String phone;

    /**
     * Role assigned to the user (e.g., "USER", "ADMIN").
     */
    private String role;

    /**
     * URL or Base64-encoded profile image.
     */
    private String profileImage;

    /**
     * City of residence.
     */
    private String city;

    /**
     * State of residence.
     */
    private String state;

    /**
     * Postal pincode.
     */
    private String pincode;

    /**
     * Whether the user prefers dark mode in the UI.
     */
    private boolean darkMode;

    /**
     * Timestamp of when the user account was created.
     */
    private LocalDateTime createdAt;
}
