package com.smartspace.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Embedded sub-document representing an estimated cost range.
 *
 * <p>Used within {@link Recommendation} and {@link SavedDesign} to store
 * the minimum and maximum projected construction costs.</p>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostEstimate {

    /** Minimum estimated cost. */
    private double min;

    /** Maximum estimated cost. */
    private double max;

    /** ISO 4217 currency code. Defaults to {@code "INR"}. */
    @Builder.Default
    private String currency = "INR";
}
