package com.smartspace.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

/**
 * MongoDB document representing a pre-designed floor-plan template.
 *
 * <p>Templates are the building blocks of the SmartSpace AI recommendation
 * engine.  Each template describes a specific architectural layout with
 * attributes such as bedroom count, bathroom count, style, estimated cost
 * range, and available features.  The {@link com.smartspace.engine.RecommendationEngine}
 * scores templates against a user's {@link HouseRequirement} to find the
 * best-fitting designs.</p>
 *
 * <h3>Style Values</h3>
 * <ul>
 *   <li>{@code COMPACT}</li>
 *   <li>{@code STANDARD}</li>
 *   <li>{@code PREMIUM}</li>
 *   <li>{@code LUXURY}</li>
 *   <li>{@code VILLA}</li>
 * </ul>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "floor_plan_templates")
public class FloorPlanTemplate {

    /** Unique identifier (MongoDB ObjectId as String). */
    @Id
    private String id;

    /** Human-readable template name, e.g. "Modern 2BHK Compact". */
    @Indexed
    private String name;

    /** Short description of the layout. */
    private String description;

    /**
     * Architectural style classification.
     * Accepted values: {@code COMPACT}, {@code STANDARD}, {@code PREMIUM},
     * {@code LUXURY}, {@code VILLA}.
     */
    @Indexed
    private String style;

    /** Number of bedrooms in this template. */
    private int bedrooms;

    /** Number of bathrooms in this template. */
    private int bathrooms;

    /** Number of floors / storeys. */
    private int floors;

    // ──────────────── Cost ────────────────

    /** Estimated minimum construction cost in Indian Lakhs (₹). */
    private double estimatedCostMin;

    /** Estimated maximum construction cost in Indian Lakhs (₹). */
    private double estimatedCostMax;

    // ──────────────── Features ────────────────

    /** Whether the template includes covered parking. */
    private boolean hasParking;

    /** Whether the template includes a garden / landscaped area. */
    private boolean hasGarden;

    /** Whether the template includes one or more balconies. */
    private boolean hasBalcony;

    /** Whether the kitchen layout is open-plan. */
    private boolean openKitchen;

    /** Whether the template includes a walk-in closet. */
    private boolean hasWalkInCloset;

    /** Whether the template includes a dedicated home office. */
    private boolean hasHomeOffice;

    // ──────────────── Area ────────────────

    /** Minimum recommended plot area (sqft) for this template. */
    private double minPlotArea;

    /** Maximum recommended plot area (sqft) for this template. */
    private double maxPlotArea;

    /** Total built-up area of the template (sqft). */
    private double builtUpArea;

    // ──────────────── Media ────────────────

    /** URL to the 2D floor-plan image. */
    private String floorPlanImageUrl;

    /** URL to the 3D rendered view. */
    private String threeDViewUrl;

    /** Tags for search and filtering, e.g. ["vastu", "duplex", "eco"]. */
    private List<String> tags;

    /** List of template features (e.g. Vastu compliant, high ceiling). */
    private List<String> features;

    /** Tips for optimizing space usage within this template. */
    private List<String> spaceOptimizationTips;

    // ──────────────── Audit ────────────────

    /** Timestamp when the document was first persisted. */
    @CreatedDate
    private Instant createdAt;

    /** Timestamp of the most recent update. */
    @LastModifiedDate
    private Instant updatedAt;
}
