package com.smartspace.engine;

import com.smartspace.model.BuiltUpAreaBreakdown;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Immutable result produced by the {@link RecommendationEngine}.
 *
 * <p>An {@code EngineResult} encapsulates the full outcome of evaluating a
 * user's {@link com.smartspace.model.HouseRequirement} against a single
 * {@link com.smartspace.model.FloorPlanTemplate}.  The result includes:</p>
 * <ul>
 *   <li><strong>score</strong> – a normalised 0-100 compatibility score</li>
 *   <li><strong>matchedRules</strong> – human-readable descriptions of every
 *       rule that contributed positively</li>
 *   <li><strong>spaceUtilizationTips</strong> – actionable tips for optimising
 *       the available space</li>
 *   <li><strong>constructionAdvice</strong> – material and finish
 *       recommendations tied to the budget bracket</li>
 *   <li><strong>estimatedCostMin / estimatedCostMax</strong> – projected
 *       construction cost range in Indian Lakhs (₹)</li>
 *   <li><strong>futureExpansionAdvice</strong> – guidance when the user has
 *       indicated interest in future vertical or horizontal expansion</li>
 *   <li><strong>recommendedStyle</strong> – the architectural style label best
 *       matching the requirement</li>
 *   <li><strong>layoutSummary</strong> – a prose description of the
 *       recommended layout</li>
 * </ul>
 *
 * @author SmartSpace AI
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngineResult {

    /**
     * Compatibility score between 0 and 100 (inclusive).
     * <p>Higher values indicate a stronger match between the user's
     * requirements and the evaluated template.</p>
     */
    private int score;

    /**
     * Human-readable descriptions of every rule that matched and contributed
     * points to the score.
     */
    private List<String> matchedRules;

    /** Actionable tips for maximising use of available space. */
    private List<String> spaceUtilizationTips;

    /** Construction-related advice (materials, finishes, structural). */
    private List<String> constructionAdvice;

    /** Lower bound of the estimated construction cost in Lakhs (₹). */
    private double estimatedCostMin;

    /** Upper bound of the estimated construction cost in Lakhs (₹). */
    private double estimatedCostMax;

    /** Advice related to future expansion possibilities. */
    private String futureExpansionAdvice;

    /**
     * Recommended architectural style label.
     * Possible values: {@code COMPACT}, {@code STANDARD}, {@code PREMIUM},
     * {@code LUXURY}, {@code VILLA}.
     */
    private String recommendedStyle;

    /** A brief prose summary of the recommended layout. */
    private String layoutSummary;

    /** Calculated built-up area in sqft (sum of all generated room areas). */
    private double builtUpArea;

    /** Full breakdown of how built-up area was derived from the plot. */
    private BuiltUpAreaBreakdown builtUpAreaBreakdown;
}
