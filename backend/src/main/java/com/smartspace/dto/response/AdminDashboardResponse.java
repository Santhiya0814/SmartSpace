package com.smartspace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for the admin dashboard overview.
 *
 * <p>Aggregates platform-wide statistics and recent activity data
 * to power the admin dashboard UI. Includes user counts,
 * recommendation metrics, and trend data.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {

    /**
     * Total number of registered users on the platform.
     */
    private long totalUsers;

    /**
     * Total number of recommendations generated across all users.
     */
    private long totalRecommendations;

    /**
     * Total number of designs saved (bookmarked) by users.
     */
    private long totalSavedDesigns;

    /**
     * Total number of floor plan templates available in the system.
     */
    private long totalTemplates;

    /**
     * Breakdown of recommendation counts by architectural style.
     * Key: style name (e.g., "Modern"), Value: count of recommendations.
     */
    private Map<String, Long> popularStyles;

    /**
     * List of the most recent recommendations for monitoring and review.
     */
    private List<RecommendationResponse> recentRecommendations;
}
