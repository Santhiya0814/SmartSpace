package com.smartspace.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for a floor plan template.
 *
 * <p>Provides the complete representation of a floor plan template
 * as returned by the API. Includes all configuration details,
 * features, cost estimates, and audit timestamps.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FloorPlanTemplateResponse {

    /**
     * Unique identifier of the template.
     */
    private String id;

    /**
     * Display name of the template.
     */
    private String templateName;

    /**
     * Architectural style (e.g., "Modern", "Traditional", "Contemporary").
     */
    private String style;

    /**
     * Minimum plot area (in sq ft) this template is designed for.
     */
    private Double minArea;

    /**
     * Maximum plot area (in sq ft) this template can accommodate.
     */
    private Double maxArea;

    /**
     * Number of bedrooms.
     */
    private Integer bedrooms;

    /**
     * Number of bathrooms.
     */
    private Integer bathrooms;

    /**
     * Number of floors.
     */
    private Integer floors;

    /**
     * Whether the template includes a parking area.
     */
    private boolean hasParking;

    /**
     * Whether the template includes a garden space.
     */
    private boolean hasGarden;

    /**
     * Whether the template includes balconies.
     */
    private boolean hasBalcony;

    /**
     * Whether the template includes a walk-in closet.
     */
    private boolean hasWalkInCloset;

    /**
     * Whether the template includes a home office space.
     */
    private boolean hasHomeOffice;

    /**
     * Minimum estimated construction cost in Lakhs (INR).
     */
    private Double estimatedCostMin;

    /**
     * Maximum estimated construction cost in Lakhs (INR).
     */
    private Double estimatedCostMax;

    /**
     * Detailed description of the template.
     */
    private String description;

    /**
     * List of notable features of this template.
     */
    private List<String> features;

    /**
     * Tips for optimizing space usage with this template.
     */
    private List<String> spaceOptimizationTips;

    /**
     * URL of the template's preview image or floor plan diagram.
     */
    private String imageUrl;

    /**
     * Searchable tags for categorization.
     */
    private List<String> tags;

    /**
     * Timestamp when the template was created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp when the template was last updated.
     */
    private LocalDateTime updatedAt;
}
