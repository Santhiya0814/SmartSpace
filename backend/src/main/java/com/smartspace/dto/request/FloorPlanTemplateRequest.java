package com.smartspace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for creating or updating a floor plan template.
 *
 * <p>Used by administrators to manage the template catalog that powers
 * the AI recommendation engine. Each template represents a distinct
 * architectural style and configuration.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FloorPlanTemplateRequest {

    /**
     * Unique display name for the template (e.g., "Modern 3BHK Villa").
     */
    @NotBlank(message = "Template name is required")
    private String templateName;

    /**
     * Architectural style (e.g., "Modern", "Traditional", "Contemporary", "Minimalist").
     */
    @NotBlank(message = "Style is required")
    private String style;

    /**
     * Minimum plot area (in sq ft) this template is designed for.
     */
    @NotNull(message = "Minimum area is required")
    private Double minArea;

    /**
     * Maximum plot area (in sq ft) this template can accommodate.
     */
    @NotNull(message = "Maximum area is required")
    private Double maxArea;

    /**
     * Number of bedrooms in this template.
     */
    @NotNull(message = "Number of bedrooms is required")
    private Integer bedrooms;

    /**
     * Number of bathrooms in this template.
     */
    @NotNull(message = "Number of bathrooms is required")
    private Integer bathrooms;

    /**
     * Number of floors. Defaults to 1 if not specified.
     */
    @Builder.Default
    private Integer floors = 1;

    /**
     * Whether the template includes a parking area.
     */
    private boolean hasParking;

    /**
     * Whether the template includes a garden space.
     */
    private boolean hasGarden;

    /**
     * Whether the template includes one or more balconies.
     */
    private boolean hasBalcony;

    /**
     * Whether the template includes a walk-in closet in the master bedroom.
     */
    private boolean hasWalkInCloset;

    /**
     * Whether the template includes a dedicated home office space.
     */
    private boolean hasHomeOffice;

    /**
     * Minimum estimated construction cost in Lakhs (INR).
     */
    @NotNull(message = "Estimated minimum cost is required")
    private Double estimatedCostMin;

    /**
     * Maximum estimated construction cost in Lakhs (INR).
     */
    @NotNull(message = "Estimated maximum cost is required")
    private Double estimatedCostMax;

    /**
     * Optional detailed description of the template.
     */
    private String description;

    /**
     * List of notable features (e.g., "Double-height living room", "Vastu-compliant").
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
     * Searchable tags for categorization (e.g., "luxury", "compact", "eco-friendly").
     */
    private List<String> tags;
}
