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
 * MongoDB document representing a design that a user has bookmarked / saved.
 *
 * <p>Stored in the {@code savedDesigns} collection. A saved design is
 * essentially a denormalized snapshot of a {@link Recommendation} that the
 * user chose to keep for future reference, enriched with personal notes and tags.</p>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "savedDesigns")
public class SavedDesign {

    /** MongoDB-generated unique identifier. */
    @Id
    private String id;

    /** Reference to the user who saved this design. */
    @Indexed
    private String userId;

    /** Reference to the originating {@link Recommendation}. */
    private String recommendationId;

    /** Name of the floor-plan template. */
    private String templateName;

    /** Architectural style of the design. */
    private String style;

    /** Match score carried over from the recommendation (0–100). */
    private int score;

    /** User-provided personal notes about this design. */
    private String notes;

    /** User-defined tags for personal organisation. */
    private List<String> tags;

    /** Snapshot of the house requirements at the time of saving. */
    private HouseRequirement requirement;

    /** Estimated cost range at the time of saving. */
    private CostEstimate estimatedCost;

    /** URL or path to the design's preview image. */
    private String imageUrl;

    /** Room layout coordinates. */
    private List<Room> rooms;

    /** History of room modifications. */
    private List<List<Room>> versionHistory;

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

    /** Construction cost per sqft. */
    private double constructionCostPerSqft;

    /** Timestamp when this design was saved. */
    @CreatedDate
    private LocalDateTime savedAt;
}
