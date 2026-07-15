package com.smartspace.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for capturing house requirements from the user.
 *
 * <p>This DTO collects all the parameters needed by the AI recommendation
 * engine to suggest optimal floor plan templates. It covers spatial
 * requirements, budget constraints, lifestyle preferences, and
 * special requirements.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HouseRequirementRequest {

    /**
     * Total plot area in square feet. Minimum 100 sq ft.
     */
    @NotNull(message = "Plot area is required")
    @Min(value = 100, message = "Plot area must be at least 100 sq ft")
    private Double plotArea;

    /**
     * Total budget in Lakhs (INR). Must be at least 1 Lakh.
     */
    @NotNull(message = "Budget is required")
    @Min(value = 1, message = "Budget must be at least 1 Lakh")
    private Double budget;

    /**
     * BHK type preference (e.g., "1BHK", "2BHK", "3BHK", "4BHK").
     */
    @NotBlank(message = "BHK type is required")
    private String bhkType;

    /**
     * Number of family members who will reside in the house.
     * Used to optimize space allocation.
     */
    @NotNull(message = "Family size is required")
    @Min(value = 1, message = "Family size must be at least 1")
    @Max(value = 20, message = "Family size cannot exceed 20")
    private Integer familySize;

    /**
     * Number of bathrooms required. Minimum 1.
     */
    @NotNull(message = "Number of bathrooms is required")
    @Min(value = 1, message = "At least 1 bathroom is required")
    private Integer bathrooms;

    /**
     * Number of floors for the house. Between 1 and 5.
     */
    @NotNull(message = "Number of floors is required")
    @Min(value = 1, message = "At least 1 floor is required")
    @Max(value = 5, message = "Maximum 5 floors allowed")
    private Integer floors;

    /**
     * Whether the house should include a dedicated parking area.
     */
    private boolean hasParking;

    /**
     * Whether the house should include a garden space.
     */
    private boolean hasGarden;

    /**
     * Whether the house should include one or more balconies.
     */
    private boolean hasBalcony;

    /**
     * Kitchen style preference (e.g., "Open", "Closed", "Semi-Open", "Modular").
     */
    @NotBlank(message = "Kitchen preference is required")
    private String kitchenPreference;

    /**
     * Preferred facing direction of the house (e.g., "North", "South", "East", "West").
     * Optional field.
     */
    private String facingDirection;

    /**
     * Whether the design should accommodate future expansion possibilities.
     */
    private boolean futureExpansion;

    /**
     * Any special requirements or additional notes from the user.
     * Optional free-text field.
     */
    private String specialRequirements;
}
