package com.smartspace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.smartspace.engine.VastuEngine;
import com.smartspace.model.Room;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for a single AI-generated floor plan recommendation.
 *
 * <p>Encapsulates the result of the recommendation engine, including
 * the matched template, compatibility score, actionable tips,
 * and cost estimates. This is the primary output of the
 * SmartSpace AI recommendation workflow.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {

    /**
     * Unique identifier of this recommendation.
     */
    private String id;

    /**
     * Display name of the matched floor plan template.
     */
    private String templateName;

    /**
     * ID of the matched floor plan template.
     */
    private String templateId;

    /**
     * Compatibility score (0–100) indicating how well this template
     * matches the user's requirements.
     */
    private int score;

    /**
     * Architectural style of the recommended template
     * (e.g., "Modern", "Traditional").
     */
    private String style;

    /**
     * List of rule-based reasons explaining why this template was matched.
     */
    private List<String> matchedRules;

    /**
     * AI-generated tips for optimizing space utilization with this template.
     */
    private List<String> spaceUtilizationTips;

    /**
     * Practical construction advice relevant to this recommendation.
     */
    private List<String> constructionAdvice;

    /**
     * Minimum estimated construction cost in Lakhs (INR).
     */
    private double estimatedCostMin;

    /**
     * Maximum estimated construction cost in Lakhs (INR).
     */
    private double estimatedCostMax;

    /**
     * Advice on future expansion possibilities for this design.
     */
    private String futureExpansionAdvice;

    /**
     * A concise textual summary of the recommended layout.
     */
    private String layoutSummary;

    /**
     * URL of the floor plan image or 3D rendering.
     */
    private String imageUrl;

    /**
     * Timestamp when this recommendation was generated.
     */
    private LocalDateTime createdAt;

    /** Generated room layout for the floor plan canvas. */
    private List<Room> rooms;

    /** Vastu compatibility score (0-100). */
    private int vastuScore;

    /** Ventilation quality score (0-100). */
    private int ventilationScore;

    /** Space utilization percentage (0-100). */
    private int spaceUtilization;

    /** Natural light score (0-100). */
    private int naturalLightScore;

    /** Privacy score (0-100). */
    private int privacyScore;

    /** Accessibility score (0-100). */
    private int accessibilityScore;

    /** Estimated construction cost per sqft in INR. */
    private double constructionCostPerSqft;

    /** Calculated built-up area in sqft (excludes garden and parking). */
    private double builtUpArea;

    /** Detailed vastu compliance per room. */
    private VastuEngine.VastuResult vastuDetail;
}
