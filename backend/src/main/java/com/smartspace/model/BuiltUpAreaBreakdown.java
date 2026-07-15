package com.smartspace.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Breakdown of how the built-up area is derived from the plot.
 *
 * <p>All values are in square feet. The calculation follows NBC 2016
 * residential setback norms:</p>
 * <ul>
 *   <li>Front setback: 5 ft (road-facing side)</li>
 *   <li>Rear setback: 3 ft</li>
 *   <li>Side setbacks: 3 ft each (left and right)</li>
 * </ul>
 *
 * <p>Formula:</p>
 * <pre>
 *   setbackDeduction  = plotArea - (buildableWidth × buildableDepth)
 *   groundFloorArea   = buildableWidth × buildableDepth - parkingArea - gardenArea
 *   totalBuiltUpArea  = groundFloorArea × floors
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuiltUpAreaBreakdown {

    /** Total plot area as provided by the user (sqft). */
    private double plotArea;

    /** Front setback applied (ft). Default: 5 ft per NBC 2016. */
    private double frontSetbackFt;

    /** Rear setback applied (ft). Default: 3 ft per NBC 2016. */
    private double rearSetbackFt;

    /** Left side setback applied (ft). Default: 3 ft per NBC 2016. */
    private double leftSetbackFt;

    /** Right side setback applied (ft). Default: 3 ft per NBC 2016. */
    private double rightSetbackFt;

    /** Area lost to all four setbacks combined (sqft). */
    private double setbackDeduction;

    /** Buildable footprint after setbacks: buildableWidth × buildableDepth (sqft). */
    private double buildableFootprint;

    /** Area reserved for covered parking on the ground floor (sqft). 0 if not requested. */
    private double parkingArea;

    /** Area reserved for garden on the ground floor (sqft). 0 if not requested. */
    private double gardenArea;

    /** Net ground floor built-up area: buildableFootprint − parkingArea − gardenArea (sqft). */
    private double groundFloorBuiltUp;

    /** Number of floors. */
    private int floors;

    /**
     * Total built-up area across all floors: groundFloorBuiltUp × floors (sqft).
     * This is the value used for cost estimation.
     */
    private double totalBuiltUpArea;

    /**
     * Human-readable note listing the assumptions used
     * (e.g. default setback values, standard parking dimensions).
     */
    private String assumptions;
}
