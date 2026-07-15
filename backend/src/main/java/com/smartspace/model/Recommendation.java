package com.smartspace.model;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB document representing an AI-generated floor-plan recommendation.
 *
 * <p>Stored in the {@code recommendations} collection. Each recommendation
 * is linked to a {@link User} via {@code userId} and embeds a snapshot of
 * the original {@link HouseRequirement} along with a {@link CostEstimate}.</p>
 *
 * <p>The {@code score} field (0–100) indicates how closely the recommended
 * template matches the user's requirements, as determined by the rule engine.</p>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "recommendations")
public class Recommendation {

    /** MongoDB-generated unique identifier. */
    @Id
    private String id;

    /** Reference to the user who requested this recommendation. */
    @Indexed
    private String userId;

    /** Snapshot of the house requirements used to generate this recommendation. */
    private HouseRequirement requirement;

    /** ID of the {@link FloorPlanTemplate} that was recommended. */
    private String recommendedTemplateId;

    /** Human-readable name of the recommended template. */
    private String recommendedTemplateName;

    /** Match score between 0 (poor) and 100 (perfect). */
    private int score;

    /** List of rule identifiers / descriptions that matched. */
    private List<String> matchedRules;

    /** AI-generated tips for maximizing space utilization. */
    private List<String> spaceUtilizationTips;

    /** Practical construction advice tailored to the recommendation. */
    private List<String> constructionAdvice;

    /** Estimated construction cost range. */
    private CostEstimate estimatedCost;

    /** Advice on how to accommodate future expansion. */
    private String futureExpansionAdvice;

    /** Recommended architectural style explanation. */
    private String styleRecommendation;

    /** Brief summary of the suggested layout. */
    private String layoutSummary;

    /** Room layout coordinates. */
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

    /** Construction cost per sqft in INR. */
    private double constructionCostPerSqft;

    /** Calculated built-up area in sqft (excludes garden and parking). */
    private double builtUpArea;

    /** Timestamp when this recommendation was generated. */
    @CreatedDate
    private LocalDateTime createdAt;
}
