package com.smartspace.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for user authentication (login).
 *
 * <p>Captures the credentials required to authenticate a user
 * against the SmartSpace AI platform.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * Registered email address of the user.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    /**
     * Account password for authentication.
     */
    @NotBlank(message = "Password is required")
    private String password;
}
