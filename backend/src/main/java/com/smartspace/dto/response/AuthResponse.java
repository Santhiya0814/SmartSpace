package com.smartspace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO returned after successful authentication (login or registration).
 *
 * <p>Contains the JWT access token along with essential user information
 * needed by the frontend to initialize the user session.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    /**
     * JWT access token for authenticating subsequent API requests.
     */
    private String token;

    /**
     * Token type. Defaults to "Bearer" for standard JWT usage.
     */
    @Builder.Default
    private String type = "Bearer";

    /**
     * Unique identifier of the authenticated user.
     */
    private String userId;

    /**
     * Full name of the authenticated user.
     */
    private String name;

    /**
     * Email address of the authenticated user.
     */
    private String email;

    /**
     * Role assigned to the user (e.g., "USER", "ADMIN").
     */
    private String role;
}
