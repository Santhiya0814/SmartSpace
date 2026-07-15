package com.smartspace.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for saving (bookmarking) a design recommendation.
 *
 * <p>Allows users to save a specific recommendation from the AI engine
 * for later reference, with optional personal notes and organizational tags.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaveDesignRequest {

    /**
     * ID of the recommendation to save.
     * Must reference an existing recommendation generated for this user.
     */
    @NotBlank(message = "Recommendation ID is required")
    private String recommendationId;

    /**
     * Optional personal notes or annotations about the saved design.
     */
    private String notes;

    /**
     * Optional tags for organizing saved designs (e.g., "favorite", "backup-plan").
     */
    private List<String> tags;
}
