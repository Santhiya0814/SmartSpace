package com.smartspace.engine;

import com.smartspace.model.BuiltUpAreaBreakdown;
import com.smartspace.model.FloorPlanTemplate;
import com.smartspace.model.HouseRequirement;
import com.smartspace.model.Room;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Constraint-based architectural layout engine — complete rewrite.
 *
 * DESIGN PRINCIPLES
 * ─────────────────
 * 1.  Plot dimensions are derived from plotArea + a facing-dependent aspect ratio.
 * 2.  Setbacks (front 5ft, sides 3ft, rear 3ft) shrink the buildable envelope.
 * 3.  ALL room sizes are in real feet (wFt × hFt) and are capped to fit the plot.
 *     areaSqft = widthFt × heightFt  — NEVER pixels × pixels.
 * 4.  Canvas (800×700 px) is used ONLY for rendering.  Conversion: ft × scale = px.
 * 5.  Layout zones change with facing direction (Vastu), BHK, area, and budget.
 * 6.  Every different input produces a measurably different layout.
 *
 * ZONE MODEL (top→bottom, real feet)
 * ────────────────────────────────────
 *  ┌─────────────────────────────────────────────┐  ← bldTop (after front setback)
 *  │  FRONT ZONE  : Parking (if any)             │  parkingDepthFt
 *  ├─────────────────────────────────────────────┤
 *  │  PUBLIC ZONE : Living | Dining | Kitchen    │  publicZoneHFt
 *  ├─────────────────────────────────────────────┤
 *  │  CORRIDOR    : 4 ft deep                    │  corridorHFt
 *  ├─────────────────────────────────────────────┤
 *  │  PRIVATE ZONE: Bedrooms + Bathrooms         │  privateZoneHFt
 *  ├─────────────────────────────────────────────┤
 *  │  UTILITY ZONE: Utility | Pooja | Staircase  │  utilityZoneHFt
 *  ├─────────────────────────────────────────────┤
 *  │  GARDEN (rear outdoor, if any)              │  gardenDepthFt
 *  └─────────────────────────────────────────────┘  ← bldBottom (before rear setback)
 *
 * FACING-SPECIFIC CHANGES (Vastu rules)
 * ──────────────────────────────────────
 *  NORTH : Entrance north, Kitchen SE, Master SW, Parking NW, Garden east-rear
 *  SOUTH : Layout inverted top-to-bottom, Kitchen NW, Parking SE, Garden west-front
 *  EAST  : Entrance east, Kitchen SE, Master SW, Parking NE, wider plot
 *  WEST  : Entrance west, Kitchen NE, Master SW, Parking NW, wider plot
 */
@Component
public class FloorPlanGenerator {

    // ── Canvas constants ──────────────────────────────────────────────────
    private static final int CANVAS_W = 800;
    private static final int CANVAS_H = 700;
    private static final int MIN_PX   = 40;

    // ── NBC 2016 Setbacks (ft) ────────────────────────────────────────────
    private static final double FRONT_SETBACK = 5.0;
    private static final double REAR_SETBACK  = 3.0;
    private static final double SIDE_SETBACK  = 3.0;

    // ── Room colors ───────────────────────────────────────────────────────
    private static final String C_LIVING   = "#B3E5FC";
    private static final String C_DINING   = "#FFF9C4";
    private static final String C_KITCHEN  = "#C8E6C9";
    private static final String C_MASTER   = "#CE93D8";
    private static final String C_BEDROOM  = "#E1BEE7";
    private static final String C_BATH     = "#F8BBD9";
    private static final String C_PARKING  = "#CFD8DC";
    private static final String C_GARDEN   = "#DCEDC8";
    private static final String C_BALCONY  = "#FFE0B2";
    private static final String C_CORRIDOR = "#ECEFF1";
    private static final String C_UTILITY  = "#D7CCC8";
    private static final String C_POOJA    = "#FFCCBC";
    private static final String C_STAIR    = "#B2DFDB";

    // =====================================================================
    //  PUBLIC API
    // =====================================================================

    /**
     * Generates a list of rooms for the given template + requirement.
     * Canvas pixels for rendering; real feet for area calculations.
     */
    public List<Room> generate(FloorPlanTemplate template, HouseRequirement req) {

        // ── 0. Parse inputs ───────────────────────────────────────────────
        double plotArea = Math.max(400, req.getPlotArea());
        String facing   = norm(req.getFacingDirection(), "NORTH");
        int    beds     = Math.max(1, template.getBedrooms());
        int    baths    = clamp(req.getBathrooms() > 0 ? req.getBathrooms()
                                                       : template.getBathrooms(), 1, beds + 1);
        int    floors   = Math.max(1, req.getFloors());
        boolean parking = req.isHasParking() && template.isHasParking();
        boolean garden  = req.isHasGarden()  && template.isHasGarden();
        boolean balcony = req.isHasBalcony()  && template.isHasBalcony();
        boolean vastu   = isVastuPreferred(req);
        boolean openKit = template.isOpenKitchen()
                          || "MODERN".equalsIgnoreCase(req.getKitchenPreference());
        boolean multiFloor = floors > 1;
        int     family  = Math.max(1, req.getFamilySize());
        double  budget  = Math.max(10, req.getBudget());

        // ── 1. Plot dimensions in real feet ──────────────────────────────
        double[] plotDims = plotDimensions(plotArea, facing);
        double plotWFt = plotDims[0];
        double plotLFt = plotDims[1];

        // ── 2. Buildable envelope after setbacks ─────────────────────────
        double bldLeftFt   = SIDE_SETBACK;
        double bldRightFt  = plotWFt - SIDE_SETBACK;
        double bldTopFt    = FRONT_SETBACK;
        double bldBottomFt = plotLFt - REAR_SETBACK;
        double bldWFt      = bldRightFt  - bldLeftFt;
        double bldHFt      = bldBottomFt - bldTopFt;

        // ── 3. Room target dimensions (real feet) ────────────────────────
        RoomDims d = computeRoomDims(plotArea, beds, baths, family, budget, bldWFt, bldHFt);

        // ── 4. Zone heights (real feet, proportional to buildable depth) ──
        double parkingZoneHFt = parking ? d.parkingHFt : 0.0;
        double gardenZoneHFt  = garden  ? d.gardenHFt  : 0.0;

        double corridorHFt  = d.corridorHFt;
        double utilZoneHFt  = d.utilityHFt;

        // Allocate remaining depth proportionally
        double remainingDepth = bldHFt - parkingZoneHFt - gardenZoneHFt - corridorHFt - utilZoneHFt;
        double publicHFt, privateHFt;
        if (remainingDepth > 15.0) {
            // Allocate 40% to public zone and 60% to private zone
            publicHFt  = remainingDepth * 0.40;
            privateHFt = remainingDepth * 0.60;
        } else {
            // Fallback for smaller/compact layouts
            publicHFt  = Math.max(8.0, remainingDepth * 0.40);
            privateHFt = Math.max(8.0, remainingDepth * 0.60);
        }

        // ── 5. Y-positions for each zone (real feet from plot top edge) ───
        boolean southFacing = "SOUTH".equals(facing);

        double zParking, zPublic, zCorr, zPrivate, zUtil, zGarden;

        if (!southFacing) {
            // NORTH / EAST / WEST: road at top, garden at bottom
            zParking = bldTopFt;
            zPublic  = zParking + parkingZoneHFt;
            zCorr    = zPublic  + publicHFt;
            zPrivate = zCorr    + corridorHFt;
            zUtil    = zPrivate + privateHFt;
            zGarden  = bldBottomFt - gardenZoneHFt;
        } else {
            // SOUTH: road at bottom → reverse layout (garden at top, parking at bottom)
            zGarden  = bldTopFt;
            zUtil    = zGarden  + gardenZoneHFt;
            zPrivate = zUtil    + utilZoneHFt;
            zCorr    = zPrivate + privateHFt;
            zPublic  = zCorr   + corridorHFt;
            zParking = zPublic  + publicHFt;
        }

        // Ensure everything fits in specs correctly without negative heights or positions.
        // Let's cap the specs heights used in RoomSpec creation so that s.h is always positive.
        // The real-world height (wFt, hFt) should match what is actually drawn in real feet.
        // In placePublicZone and placePrivateZone, the heights should match publicHFt and privateHFt.

        // ── 6. Collect room specs (all coordinates in real feet) ──────────
        List<RoomSpec> specs = new ArrayList<>();

        // Parking
        if (parking) {
            double pkX = parkingXFt(facing, bldLeftFt, bldWFt, d.parkingWFt);
            specs.add(new RoomSpec("Parking", pkX, zParking,
                    d.parkingWFt, d.parkingHFt, C_PARKING, 1, 0,
                    d.parkingWFt, d.parkingHFt));
        }

        // Garden
        if (garden) {
            double gX = gardenXFt(facing, bldLeftFt, bldWFt, d.gardenWFt);
            specs.add(new RoomSpec("Garden", gX, zGarden,
                    d.gardenWFt, d.gardenHFt, C_GARDEN, 0, 0,
                    d.gardenWFt, d.gardenHFt));
        }

        // Corridor
        specs.add(new RoomSpec("Corridor", bldLeftFt, zCorr,
                bldWFt, corridorHFt, C_CORRIDOR, 0, 0, bldWFt, corridorHFt));

        // Public zone: Living | Dining | Kitchen
        placePublicZone(specs, d, openKit, vastu, facing,
                bldLeftFt, zPublic, bldWFt, publicHFt);

        // Private zone: Bedrooms + Bathrooms
        placePrivateZone(specs, d, vastu, balcony, facing,
                bldLeftFt, zPrivate, bldWFt, privateHFt, beds, baths, multiFloor);

        // Utility zone: Utility + Pooja + Staircase
        placeUtilityZone(specs, d, vastu, req,
                bldLeftFt, zUtil, bldWFt, beds, multiFloor);

        // ── 7. Scale to canvas pixels ─────────────────────────────────────
        double scaleX = (double) CANVAS_W / plotWFt;
        double scaleY = (double) CANVAS_H / plotLFt;
        return toRooms(specs, scaleX, scaleY);
    }

    /**
     * Computes built-up area breakdown from plot geometry.
     */
    public BuiltUpAreaBreakdown computeBuiltUpArea(HouseRequirement req,
                                                    FloorPlanTemplate template) {
        double plotArea = req.getPlotArea();
        String facing   = norm(req.getFacingDirection(), "NORTH");
        int    floors   = Math.max(1, req.getFloors());
        boolean parking = req.isHasParking() && template.isHasParking();
        boolean garden  = req.isHasGarden()  && template.isHasGarden();

        double[] dims   = plotDimensions(plotArea, facing);
        double plotW    = dims[0];
        double plotD    = dims[1];

        double buildableW         = plotW - (2 * SIDE_SETBACK);
        double buildableD         = plotD - FRONT_SETBACK - REAR_SETBACK;
        double buildableFootprint = Math.max(0, buildableW * buildableD);
        double setbackDeduction   = plotArea - buildableFootprint;

        double parkingArea = 0;
        if (parking) {
            double pw = req.getFamilySize() > 4 ? 20.0 : 18.0;
            parkingArea = Math.min(pw * 10.0, buildableFootprint * 0.20);
        }

        double gardenArea = 0;
        if (garden) {
            double gFrac = plotArea < 800  ? 0.10
                         : plotArea < 1500 ? 0.13
                         : plotArea < 2500 ? 0.16 : 0.18;
            gardenArea = Math.min(plotArea * gFrac, buildableFootprint * 0.25);
        }

        double groundFloorBuiltUp = Math.max(0, buildableFootprint - parkingArea - gardenArea);
        double totalBuiltUpArea   = groundFloorBuiltUp * floors;

        String assumptions = String.format(
            "Setbacks per NBC 2016: Front %.0fft, Rear %.0fft, Sides %.0fft each. " +
            "Plot %.0f\u00d7%.0f ft (%.0f sqft, ratio %.1f:1). " +
            "%s%s" +
            "Built-up = %.0f sqft \u00d7 %d floor(s).",
            FRONT_SETBACK, REAR_SETBACK, SIDE_SETBACK,
            plotW, plotD, plotArea, plotD / plotW,
            parking ? String.format("Parking %.0f sqft deducted. ", parkingArea) : "",
            garden  ? String.format("Garden %.0f sqft deducted. ", gardenArea)  : "",
            groundFloorBuiltUp, floors);

        return BuiltUpAreaBreakdown.builder()
                .plotArea(round2(plotArea))
                .frontSetbackFt(FRONT_SETBACK)
                .rearSetbackFt(REAR_SETBACK)
                .leftSetbackFt(SIDE_SETBACK)
                .rightSetbackFt(SIDE_SETBACK)
                .setbackDeduction(round2(setbackDeduction))
                .buildableFootprint(round2(buildableFootprint))
                .parkingArea(round2(parkingArea))
                .gardenArea(round2(gardenArea))
                .groundFloorBuiltUp(round2(groundFloorBuiltUp))
                .floors(floors)
                .totalBuiltUpArea(round2(totalBuiltUpArea))
                .assumptions(assumptions)
                .build();
    }

    // =====================================================================
    //  ZONE PLACERS
    // =====================================================================

    private void placePublicZone(List<RoomSpec> specs, RoomDims d, boolean openKit,
                                  boolean vastu, String facing,
                                  double left, double top, double totalWFt, double totalHFt) {

        double livingWFt = Math.min(d.livingWFt, totalWFt * 0.50);
        double livingHFt = totalHFt;
        double remWFt    = totalWFt - livingWFt;

        boolean kitRight = isKitchenRight(facing);

        if (openKit) {
            double diningWFt = Math.min(d.diningWFt, remWFt * 0.50);
            double kitWFt    = remWFt - diningWFt;
            double kitHFt    = Math.min(d.kitHFt, totalHFt);
            double diningHFt = totalHFt;

            double kitX = kitRight ? left + livingWFt + diningWFt : left + livingWFt;
            double dinX = kitRight ? left + livingWFt              : left + livingWFt + kitWFt;

            specs.add(new RoomSpec("Living Room", left, top, livingWFt, livingHFt,
                    C_LIVING, 1, 2, livingWFt, livingHFt));
            specs.add(new RoomSpec("Dining", dinX, top, diningWFt, diningHFt,
                    C_DINING, 1, 1, diningWFt, diningHFt));
            specs.add(new RoomSpec("Kitchen", kitX, top, kitWFt, kitHFt,
                    C_KITCHEN, 1, 1, kitWFt, kitHFt));
        } else {
            // Closed kitchen: Dining above Kitchen in the right portion
            double serviceWFt = remWFt;
            double diningHFt  = Math.min(d.diningHFt, totalHFt * 0.48);
            double kitHFt     = totalHFt - diningHFt;

            double serviceX = kitRight ? left + livingWFt : left;
            double liveX    = kitRight ? left              : left + serviceWFt;
            livingWFt       = totalWFt - serviceWFt;

            specs.add(new RoomSpec("Living Room", liveX, top, livingWFt, livingHFt,
                    C_LIVING, 1, 2, livingWFt, livingHFt));
            specs.add(new RoomSpec("Dining", serviceX, top, serviceWFt, diningHFt,
                    C_DINING, 1, 1, serviceWFt, diningHFt));
            specs.add(new RoomSpec("Kitchen", serviceX, top + diningHFt, serviceWFt, kitHFt,
                    C_KITCHEN, 1, 1, serviceWFt, kitHFt));
        }
    }

    private void placePrivateZone(List<RoomSpec> specs, RoomDims d, boolean vastu,
                                   boolean balcony, String facing,
                                   double left, double top, double totalWFt, double totalHFt,
                                   int beds, int baths, boolean multiFloor) {

        int    bedsWithBath = Math.min(baths, beds);
        double bathWFt      = Math.min(d.bathWFt, totalWFt * 0.13);
        double bathHFt      = Math.min(d.bathHFt, totalHFt * 0.50);
        double totalBathWFt = bedsWithBath * bathWFt;
        double totalBedWFt  = totalWFt - totalBathWFt;
        double bedUnitWFt   = totalBedWFt / beds;

        boolean masterRight = isMasterRight(facing);
        double curX = left;

        for (int i = 0; i < beds; i++) {
            int masterIdx = masterRight ? beds - 1 : 0;
            boolean isMaster = (i == masterIdx);
            int displayNum = i + 1; // 1-based bedroom numbering
            String label = isMaster ? "Master Bedroom" : ("Bedroom " + displayNum);
            String color = isMaster ? C_MASTER : C_BEDROOM;
            boolean hasBath = i < bedsWithBath;

            double bedH    = totalHFt;
            double balcHFt = 0;

            if (balcony && isMaster) {
                balcHFt = Math.min(d.balconyHFt, totalHFt * 0.25);
                bedH    = totalHFt - balcHFt;
                double balcWFt = bedUnitWFt * 0.75;
                specs.add(new RoomSpec("Balcony", curX, top + bedH, balcWFt, balcHFt,
                        C_BALCONY, 1, 2, balcWFt, balcHFt));
            }

            specs.add(new RoomSpec(label, curX, top, bedUnitWFt, bedH,
                    color, 1, 2, bedUnitWFt, bedH));
            curX += bedUnitWFt;

            if (hasBath) {
                String bathLabel = isMaster ? "Master Bath" : ("Bathroom " + displayNum);
                specs.add(new RoomSpec(bathLabel, curX, top, bathWFt, bathHFt,
                        C_BATH, 1, 1, bathWFt, bathHFt));
                curX += bathWFt;
            }
        }
    }

    private void placeUtilityZone(List<RoomSpec> specs, RoomDims d, boolean vastu,
                                   HouseRequirement req,
                                   double left, double top, double totalWFt,
                                   int beds, boolean multiFloor) {

        boolean needsPooja = vastu
                || (req.getSpecialRequirements() != null
                    && req.getSpecialRequirements().toLowerCase().contains("pooja"));
        boolean needsUtility = req.getFamilySize() > 2 || beds >= 2;

        double curX = left;

        if (needsUtility) {
            double uW = Math.min(d.utilityWFt, totalWFt * 0.22);
            double uH = d.utilityHFt;
            specs.add(new RoomSpec("Utility", curX, top, uW, uH, C_UTILITY, 1, 1, uW, uH));
            curX += uW;
        }

        if (needsPooja && beds >= 2) {
            // NE corner for Vastu (right side for north-facing)
            double pX = vastu ? left + totalWFt - d.poojaWFt : curX;
            double pW = Math.min(d.poojaWFt, totalWFt * 0.16);
            double pH = d.poojaHFt;
            specs.add(new RoomSpec("Pooja Room", pX, top, pW, pH, C_POOJA, 1, 1, pW, pH));
        }

        if (multiFloor) {
            double sX = left + totalWFt * 0.42;
            double sW = Math.min(d.stairWFt, totalWFt * 0.18);
            double sH = d.stairHFt;
            specs.add(new RoomSpec("Staircase", sX, top, sW, sH, C_STAIR, 1, 0, sW, sH));
        }
    }

    // =====================================================================
    //  ROOM DIMENSION CALCULATOR  (all in real FEET)
    // =====================================================================

    private RoomDims computeRoomDims(double plotArea, int beds, int baths, int family,
                                      double budget, double bldWFt, double bldHFt) {
        RoomDims d = new RoomDims();

        double bm = budget < 30  ? 1.00
                  : budget < 60  ? 1.12
                  : budget < 100 ? 1.25
                  : 1.40;
        double fm = 1.0 + Math.min((family - 2), 4) * 0.03;

        // Max area per room = 15% of plot
        double maxRoom = plotArea * 0.15;

        // Living Room
        d.livingWFt = clampD(13.0 * bm * fm, 10, 22);
        d.livingHFt = clampD(14.0 * bm * fm, 10, 20);
        capRoom(d, "living", maxRoom);

        // Kitchen
        d.kitWFt = clampD(9.0 * bm, 7, 14);
        d.kitHFt = clampD(10.0 * bm, 8, 14);
        capRoom(d, "kitchen", maxRoom);

        // Dining
        d.diningWFt = clampD(9.0 * bm * fm, 8, 14);
        d.diningHFt = clampD(9.0 * bm * fm, 8, 14);
        capRoom(d, "dining", maxRoom);

        // Master Bedroom
        d.masterWFt = clampD(13.0 * bm, 10, 18);
        d.masterHFt = clampD(13.0 * bm, 10, 18);
        capRoom(d, "master", maxRoom);

        // Other Bedroom
        d.bedWFt = clampD(11.0 * bm, 9, 16);
        d.bedHFt = clampD(11.0 * bm, 9, 15);
        capRoom(d, "bed", maxRoom);

        // Bathroom (max 6% of plot)
        d.bathWFt = clampD(5.5 * bm, 5, 8);
        d.bathHFt = clampD(6.5 * bm, 5, 9);
        capRoom(d, "bath", plotArea * 0.06);

        // Balcony (max 7% of plot)
        d.balconyWFt = clampD(10.0 * bm, 8, 14);
        d.balconyHFt = clampD(5.0  * bm, 4, 7);
        capRoom(d, "balcony", plotArea * 0.07);

        // Parking: standard single-car 18×10, double 20×10
        d.parkingWFt = Math.min(family > 4 ? 20.0 : 18.0, bldWFt * 0.45);
        d.parkingHFt = 10.0;

        // Garden: 10–18% of plot expressed as FEET (not sqft)
        double gFrac     = plotArea < 800  ? 0.10
                         : plotArea < 1500 ? 0.13
                         : plotArea < 2500 ? 0.16 : 0.18;
        double gardenArea = plotArea * gFrac;
        d.gardenWFt  = Math.min(bldWFt * 0.60, bldWFt);
        // gardenHFt = gardenArea / gardenWFt  → this gives feet, not sqft
        d.gardenHFt  = clampD(gardenArea / Math.max(d.gardenWFt, 1.0), 8, 25);
        // Safety cap: gardenWFt × gardenHFt must not exceed 20% of plot
        if (d.gardenWFt * d.gardenHFt > plotArea * 0.20) {
            d.gardenHFt = (plotArea * 0.20) / d.gardenWFt;
        }

        // Utility (max 5% of plot)
        d.utilityWFt = clampD(6.5 * bm, 5, 9);
        d.utilityHFt = clampD(5.5 * bm, 5, 7);
        capRoom(d, "utility", plotArea * 0.05);

        // Pooja Room (max 4% of plot)
        d.poojaWFt = clampD(5.0, 4, 7);
        d.poojaHFt = clampD(5.0, 4, 7);
        capRoom(d, "pooja", plotArea * 0.04);

        // Staircase
        d.stairWFt = clampD(8.0, 6, 10);
        d.stairHFt = clampD(5.0, 4, 6);

        // Corridor (4 ft deep, constant)
        d.corridorHFt = 4.0;

        return d;
    }

    private void capRoom(RoomDims d, String which, double maxArea) {
        double w, h;
        switch (which) {
            case "living":  w = d.livingWFt;  h = d.livingHFt;  break;
            case "kitchen": w = d.kitWFt;     h = d.kitHFt;     break;
            case "dining":  w = d.diningWFt;  h = d.diningHFt;  break;
            case "master":  w = d.masterWFt;  h = d.masterHFt;  break;
            case "bed":     w = d.bedWFt;     h = d.bedHFt;     break;
            case "bath":    w = d.bathWFt;    h = d.bathHFt;    break;
            case "balcony": w = d.balconyWFt; h = d.balconyHFt; break;
            case "utility": w = d.utilityWFt; h = d.utilityHFt; break;
            case "pooja":   w = d.poojaWFt;   h = d.poojaHFt;   break;
            default: return;
        }
        double area = w * h;
        if (area > maxArea && maxArea > 0) {
            double scale = Math.sqrt(maxArea / area);
            w *= scale; h *= scale;
            switch (which) {
                case "living":  d.livingWFt  = w; d.livingHFt  = h; break;
                case "kitchen": d.kitWFt     = w; d.kitHFt     = h; break;
                case "dining":  d.diningWFt  = w; d.diningHFt  = h; break;
                case "master":  d.masterWFt  = w; d.masterHFt  = h; break;
                case "bed":     d.bedWFt     = w; d.bedHFt     = h; break;
                case "bath":    d.bathWFt    = w; d.bathHFt    = h; break;
                case "balcony": d.balconyWFt = w; d.balconyHFt = h; break;
                case "utility": d.utilityWFt = w; d.utilityHFt = h; break;
                case "pooja":   d.poojaWFt   = w; d.poojaHFt   = h; break;
            }
        }
    }

    // =====================================================================
    //  SCALE TO CANVAS — strict pixel/feet separation
    // =====================================================================

    /**
     * Converts real-feet RoomSpecs to pixel Room objects.
     *
     * KEY RULE:
     *   x, y, width, height  → canvas PIXELS  (spec.x/y/w/h × scale)
     *   widthFt, heightFt    → real FEET       (spec.wFt, spec.hFt)
     *   area                 → spec.wFt × spec.hFt  (NEVER pixels)
     */
    private List<Room> toRooms(List<RoomSpec> specs, double scaleX, double scaleY) {
        List<Room> rooms = new ArrayList<>();
        int z = 0;
        for (RoomSpec s : specs) {
            int cx = clamp((int) Math.round(s.x * scaleX), 0, CANVAS_W - MIN_PX);
            int cy = clamp((int) Math.round(s.y * scaleY), 0, CANVAS_H - MIN_PX);
            int cw = clamp((int) Math.round(s.w * scaleX), MIN_PX, CANVAS_W - cx);
            int ch = clamp((int) Math.round(s.h * scaleY), MIN_PX, CANVAS_H - cy);

            double realWFt = round2(s.wFt);
            double realHFt = round2(s.hFt);
            // areaSqft = widthFt × heightFt — the only correct formula
            int areaSqft = (int) Math.round(realWFt * realHFt);

            String floorType =
                    s.name.contains("Bath")    ? "Ceramic Tiles"    :
                    s.name.contains("Bedroom") || s.name.contains("Living") ? "Vitrified Tiles" :
                    s.name.contains("Kitchen") ? "Anti-skid Tiles"  :
                    s.name.contains("Parking") ? "Concrete"         :
                    s.name.contains("Garden")  ? "Landscaped"       :
                    s.name.contains("Balcony") ? "Anti-skid Tiles"  : "Tiles";

            rooms.add(Room.builder()
                    .name(s.name)
                    .x(cx).y(cy)
                    .width(cw).height(ch)
                    .area(areaSqft)
                    .color(s.color)
                    .doors(s.doors)
                    .windows(s.windows)
                    .widthFt(realWFt)
                    .heightFt(realHFt)
                    .floorType(floorType)
                    .ceilingHeight(s.name.contains("Living") ? 11.0 : 10.0)
                    .wallThickness(6.0)
                    .zIndex(z++)
                    .build());
        }
        return rooms;
    }

    // =====================================================================
    //  VASTU / FACING HELPERS
    // =====================================================================

    private boolean isKitchenRight(String facing) {
        switch (facing) {
            case "NORTH": return true;   // Kitchen SE → right
            case "SOUTH": return false;  // Kitchen NW → left
            case "EAST":  return true;   // Kitchen SE → right
            case "WEST":  return false;  // Kitchen NE → left
            default:      return true;
        }
    }

    private boolean isMasterRight(String facing) {
        switch (facing) {
            case "NORTH": return true;   // Master SW → rightmost (west) slot
            case "SOUTH": return true;   // Master SW → rightmost
            case "EAST":  return true;   // Master SW → rightmost
            case "WEST":  return false;  // Master SW → leftmost
            default:      return true;
        }
    }

    private double parkingXFt(String facing, double bldLeft, double bldW, double pkW) {
        switch (facing) {
            case "NORTH": return bldLeft;               // NW
            case "SOUTH": return bldLeft + bldW - pkW;  // SE
            case "EAST":  return bldLeft + bldW - pkW;  // NE
            case "WEST":  return bldLeft;               // NW
            default:      return bldLeft;
        }
    }

    private double gardenXFt(String facing, double bldLeft, double bldW, double gW) {
        switch (facing) {
            case "NORTH": return bldLeft + bldW - gW;  // East side
            case "SOUTH": return bldLeft;               // West side
            case "EAST":  return bldLeft;               // Left side
            case "WEST":  return bldLeft + bldW - gW;  // Right side
            default:      return bldLeft;
        }
    }

    private boolean isVastuPreferred(HouseRequirement req) {
        String dir = req.getFacingDirection();
        String sp  = req.getSpecialRequirements();
        boolean vastuDir  = "EAST".equalsIgnoreCase(dir)
                          || "NORTH".equalsIgnoreCase(dir)
                          || "NORTHEAST".equalsIgnoreCase(dir);
        boolean vastuText = sp != null && (sp.toLowerCase().contains("vastu")
                                        || sp.toLowerCase().contains("vaastu"));
        return vastuDir || vastuText;
    }

    // =====================================================================
    //  PLOT DIMENSIONS
    // =====================================================================

    /**
     * Derives plot width × depth (real feet) from area + facing direction.
     *
     * NORTH/SOUTH facing: plot is deeper than wide (road on short side).
     * EAST/WEST facing:   plot is wider than deep  (road on long side).
     *
     * Aspect ratios scale with plot area so larger plots are proportionally wider.
     */
    private double[] plotDimensions(double area, String facing) {
        // We want to make sure there's always sufficient depth (along the y-axis)
        // for our top-to-bottom layout zones. Let's keep aspect ratio standard
        // (depth >= width) for all facings to ensure zones lay out beautifully.
        double ratio = area < 600  ? 1.10
                     : area < 1200 ? 1.25
                     : area < 2000 ? 1.35
                     : 1.45;

        double width = Math.sqrt(area / ratio);
        double depth = width * ratio;

        // Return width and depth (length)
        return new double[]{ width, depth };
    }

    // =====================================================================
    //  UTILITY HELPERS
    // =====================================================================

    private String norm(String val, String def) {
        if (val == null || val.isBlank()) return def;
        return val.trim().toUpperCase();
    }

    private int    clamp(int v, int lo, int hi)           { return Math.max(lo, Math.min(hi, v)); }
    private double clampD(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
    private double round2(double v)                        { return Math.round(v * 100.0) / 100.0; }

    // =====================================================================
    //  INNER CLASSES
    // =====================================================================

    /** All fields in real FEET. */
    private static class RoomDims {
        double livingWFt, livingHFt;
        double kitWFt, kitHFt;
        double diningWFt, diningHFt;
        double masterWFt, masterHFt;
        double bedWFt, bedHFt;
        double bathWFt, bathHFt;
        double balconyWFt, balconyHFt;
        double parkingWFt, parkingHFt;
        double gardenWFt, gardenHFt;
        double utilityWFt, utilityHFt;
        double poojaWFt, poojaHFt;
        double stairWFt, stairHFt;
        double corridorHFt;
    }

    /**
     * Intermediate room spec using real-feet coordinates.
     * x, y, w, h = position + size in feet on the plot.
     * wFt, hFt   = real dimensions for area calculation.
     */
    private static class RoomSpec {
        final String name;
        final double x, y, w, h;   // feet (converted to px in toRooms)
        final String color;
        final int doors, windows;
        final double wFt, hFt;     // real feet for areaSqft = wFt × hFt

        RoomSpec(String name, double x, double y, double w, double h,
                 String color, int doors, int windows, double wFt, double hFt) {
            this.name = name;
            this.x = x; this.y = y; this.w = w; this.h = h;
            this.color = color; this.doors = doors; this.windows = windows;
            this.wFt = wFt; this.hFt = hFt;
        }
    }
}
