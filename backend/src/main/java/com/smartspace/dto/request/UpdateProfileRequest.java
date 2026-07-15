package com.smartspace.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating user profile information.
 *
 * <p>All fields are optional to support partial updates (PATCH semantics).
 * Only non-null fields will be applied to the existing user profile.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    /**
     * Updated full name of the user.
     */
    private String name;

    /**
     * Updated phone number.
     */
    private String phone;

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
     * URL or Base64-encoded string of the profile image.
     */
    private String profileImage;

    /**
     * User's dark mode preference for the UI.
     * {@code null} indicates no change to the current setting.
     */
    private Boolean darkMode;
}
