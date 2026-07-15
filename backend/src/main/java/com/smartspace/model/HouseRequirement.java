package com.smartspace.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Embedded sub-document capturing a user's house requirements.
 *
 * <p>This snapshot is persisted alongside {@link Recommendation} and
 * {@link SavedDesign} documents so the original requirements are preserved
 * even if the user later changes their preferences.</p>
 *
 * <h3>Kitchen Preference Values</h3>
 * <ul>
 *   <li>{@code MODERN}</li>
 *   <li>{@code TRADITIONAL}</li>
 *   <li>{@code LUXURY}</li>
 * </ul>
 *
 * <h3>Facing Direction Values</h3>
 * <ul>
 *   <li>{@code NORTH}</li>
 *   <li>{@code SOUTH}</li>
 *   <li>{@code EAST}</li>
 *   <li>{@code WEST}</li>
 * </ul>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HouseRequirement {

    /** Total plot area in square feet. */
    private double plotArea;

    /** Budget in Indian Lakhs (₹). */
    private double budget;

    /** BHK type descriptor, e.g. "2BHK", "3BHK". */
    private String bhkType;

    /** Number of family members who will occupy the house. */
    private int familySize;

    /** Desired number of bathrooms. */
    private int bathrooms;

    /** Desired number of floors / storeys. */
    private int floors;

    /** Whether dedicated parking space is required. */
    private boolean hasParking;

    /** Whether a garden area is required. */
    private boolean hasGarden;

    /** Whether one or more balconies are required. */
    private boolean hasBalcony;

    /**
     * Kitchen style preference.
     * Accepted values: {@code MODERN}, {@code TRADITIONAL}, {@code LUXURY}.
     */
    private String kitchenPreference;

    /**
     * Preferred facing direction of the main entrance.
     * Accepted values: {@code NORTH}, {@code SOUTH}, {@code EAST}, {@code WEST}.
     */
    private String facingDirection;

    /** Whether the design should accommodate future expansion. */
    private boolean futureExpansion;

    /** Free-text field for any additional or special requirements. */
    private String specialRequirements;
}
