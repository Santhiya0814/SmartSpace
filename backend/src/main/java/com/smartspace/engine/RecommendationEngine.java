package com.smartspace.engine;

import com.smartspace.model.BuiltUpAreaBreakdown;
import com.smartspace.model.FloorPlanTemplate;
import com.smartspace.model.HouseRequirement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Core recommendation engine for SmartSpace AI.
 * Evaluates a user's HouseRequirement against a FloorPlanTemplate to produce an EngineResult with compatibility score and custom tips/advice.
 */
@Slf4j
@Service
public class RecommendationEngine {

    /**
     * Evaluates a template against the given house requirement.
     *
     * @param breakdown   full built-up area breakdown computed by FloorPlanGenerator
     * @param costPerSqft construction cost per sqft in INR, from SpaceEstimationService
     */
    public EngineResult evaluate(HouseRequirement requirement, FloorPlanTemplate template,
                                  BuiltUpAreaBreakdown breakdown, int costPerSqft) {
        log.debug("Evaluating template '{}' against requirement", template.getName());

        List<String> matchedRules = new ArrayList<>();
        List<String> tips = new ArrayList<>();
        List<String> advice = new ArrayList<>();

        int score = 0;

        score += evaluateAreaRules(requirement, template, matchedRules, tips, advice);
        score += evaluateBudgetRules(requirement, template, matchedRules, tips, advice);
        score += evaluateFamilySizeRules(requirement, template, matchedRules, tips, advice);
        score += evaluateStyleRules(requirement, template, matchedRules, tips, advice);
        score += evaluateFeatureRules(requirement, template, matchedRules, tips, advice);
        score += evaluateCompositeRules(requirement, template, matchedRules, tips, advice);

        int finalScore = Math.max(10, Math.min(100, score));

        // ── Dynamic cost calculation ──────────────────────────────────────
        double builtUpArea = breakdown.getTotalBuiltUpArea();
        // estimatedCost (₹ Lakhs) = totalBuiltUpArea × costPerSqft / 100_000
        double estimatedCostLakhs = (builtUpArea * costPerSqft) / 100_000.0;
        // ±10% band for min/max
        double costMin = Math.round(estimatedCostLakhs * 0.90 * 10.0) / 10.0;
        double costMax = Math.round(estimatedCostLakhs * 1.10 * 10.0) / 10.0;

        // ── Budget warning ────────────────────────────────────────────────
        double budget = requirement.getBudget();
        if (estimatedCostLakhs > budget) {
            double excess = Math.round((estimatedCostLakhs - budget) * 10.0) / 10.0;
            advice.add(String.format(
                "⚠ Estimated cost ₹%.1fL exceeds your budget of ₹%.1fL by ₹%.1fL. " +
                "Consider reducing built-up area by %.0f sqft or choosing economy-grade finishes.",
                estimatedCostLakhs, budget, excess,
                Math.ceil(excess * 100_000.0 / costPerSqft)));
        }

        // ── Assumptions note ──────────────────────────────────────────────
        advice.add("ℹ Assumptions: " + breakdown.getAssumptions());

        String styleRec = template.getStyle() != null ? template.getStyle() : "MODERN";
        String layoutSummary = String.format(
                "A beautiful %d BHK %s design with a built-up area of %.0f sqft " +
                "(ground floor: %.0f sqft × %d floor(s)). " +
                "Estimated cost: ₹%.1fL. Perfect for a family of %d.",
                template.getBedrooms(), styleRec.toLowerCase(),
                builtUpArea, breakdown.getGroundFloorBuiltUp(), breakdown.getFloors(),
                estimatedCostLakhs, requirement.getFamilySize());

        String expansionAdvice = "No future expansion requested. Foundation planned for single floor.";
        if (requirement.isFutureExpansion()) {
            expansionAdvice = "Structure optimized with heavy column footing. Provisions for vertical extension up to 2 additional floors.";
        }

        return EngineResult.builder()
                .score(finalScore)
                .matchedRules(matchedRules)
                .spaceUtilizationTips(tips)
                .constructionAdvice(advice)
                .estimatedCostMin(costMin)
                .estimatedCostMax(costMax)
                .builtUpArea(builtUpArea)
                .builtUpAreaBreakdown(breakdown)
                .futureExpansionAdvice(expansionAdvice)
                .recommendedStyle(styleRec)
                .layoutSummary(layoutSummary)
                .build();
    }

    private int evaluateAreaRules(HouseRequirement req, FloorPlanTemplate tpl, List<String> matchedRules, List<String> tips, List<String> advice) {
        int pts = 0;
        double area = req.getPlotArea();
        String style = tpl.getStyle();

        // 1. Area < 400 AND tpl.style=COMPACT
        if (area < 400 && "COMPACT".equalsIgnoreCase(style)) {
            pts += 4;
            matchedRules.add("Micro studio layout matched for compact plot (< 400 sqft)");
            tips.add("Micro studio layout optimizes every square foot with multifunctional spaces");
        }
        // 2. Area 400-600 AND tpl.bedrooms <= 2
        if (area >= 400 && area <= 600 && tpl.getBedrooms() <= 2) {
            pts += 3;
            matchedRules.add("Compact 1-2 BHK layout matches plot area (400-600 sqft)");
            tips.add("Compact 1-2 BHK is ideal for smaller plot sizes to maintain room usability");
        }
        // 3. Area 600-800 AND tpl.bedrooms == 2
        if (area > 600 && area <= 800 && tpl.getBedrooms() == 2) {
            pts += 3;
            matchedRules.add("Standard 2 BHK fits perfectly in the 600-800 sqft range");
            tips.add("Standard 2 BHK layout provides an optimal balance of living space and cost");
        }
        // 4. Area 800-1200 AND tpl.bedrooms 2-3
        if (area > 800 && area <= 1200 && tpl.getBedrooms() >= 2 && tpl.getBedrooms() <= 3) {
            pts += 3;
            matchedRules.add("Spacious 2-3 BHK matches middle-tier plot size");
            tips.add("Spacious layout with 2-3 bedrooms maximizes ventilation and movement space");
        }
        // 5. Area 1200-1800 AND tpl.bedrooms >= 3
        if (area > 1200 && area <= 1800 && tpl.getBedrooms() >= 3) {
            pts += 3;
            matchedRules.add("Generous 3 BHK layout matched for mid-to-large plot");
            tips.add("3 BHK premium layout is ideal for this generous area to accommodate guest rooms");
        }
        // 6. Area 1800-2500 AND tpl.bedrooms >= 4
        if (area > 1800 && area <= 2500 && tpl.getBedrooms() >= 4) {
            pts += 2;
            matchedRules.add("4 BHK Villa/Premium design matches large plot size");
            tips.add("4 BHK villa design optimizes flow and privacy across large floor footprints");
        }
        // 7. Area > 2500 AND (tpl.style=LUXURY OR VILLA)
        if (area > 2500 && ("LUXURY".equalsIgnoreCase(style) || "VILLA".equalsIgnoreCase(style))) {
            pts += 2;
            matchedRules.add("Luxury Villa design selected for grand plot (> 2500 sqft)");
            tips.add("Luxury villa/duplex recommended for 2500+ sqft to feature large setbacks and yards");
        }
        // 8. Area < 500 and template has no garden
        if (area < 500 && !tpl.isHasGarden()) {
            pts += 1;
            matchedRules.add("Smart layout prioritizing indoor space over garden for small plot");
        }
        // 9. Area < 600
        if (area < 600) {
            tips.add("Open kitchen layout saves 15% space in compact homes");
            if (tpl.isOpenKitchen()) {
                pts += 1;
                matchedRules.add("Open kitchen design matches space optimization recommendation");
            }
        }
        // 10. Area > 2000
        if (area > 2000) {
            tips.add("Consider dedicating space for a home theatre or multi-purpose media room");
            pts += 1;
        }

        return pts;
    }

    private int evaluateBudgetRules(HouseRequirement req, FloorPlanTemplate tpl, List<String> matchedRules, List<String> tips, List<String> advice) {
        int pts = 0;
        double budget = req.getBudget();
        double costMin = tpl.getEstimatedCostMin();
        double costMax = tpl.getEstimatedCostMax();
        String style = tpl.getStyle();

        // 11. Budget < 20L AND costMin <= 20
        if (budget < 20 && costMin <= 20) {
            pts += 3;
            matchedRules.add("Economy layout matches budget friendly constraint (< 20L)");
            advice.add("Economy layout with standard local materials and finishes is advised to stay within budget");
        }
        // 12. Budget 20-40L AND costMin <= 40
        if (budget >= 20 && budget <= 40 && costMin <= 40) {
            pts += 3;
            matchedRules.add("Standard layout fits budget tier (20-40L)");
            advice.add("Standard finishes with durable local materials and vitrified tile flooring");
        }
        // 13. Budget 40-60L AND costMin <= 60
        if (budget > 40 && budget <= 60 && costMin <= 60) {
            pts += 3;
            matchedRules.add("Semi-premium layout matches mid-tier budget (40-60L)");
            advice.add("Semi-premium finishes including high-grade vitrified tiles, modular kitchen fittings, and premium paints");
        }
        // 14. Budget 60-80L AND costMax >= 60
        if (budget > 60 && budget <= 80 && costMax >= 60) {
            pts += 3;
            matchedRules.add("Premium design aligns with higher budget tier (60-80L)");
            advice.add("Premium finishes including Italian marble in living areas and high-end bathroom fixtures");
        }
        // 15. Budget > 80L AND (LUXURY or VILLA)
        if (budget > 80 && ("LUXURY".equalsIgnoreCase(style) || "VILLA".equalsIgnoreCase(style))) {
            pts += 3;
            matchedRules.add("Luxury style matched to high-end budget (> 80L)");
            advice.add("Luxury design with walk-in closets, central air conditioning, and top-tier premium materials");
        }
        // 16. Budget > 80L and Walk-in closet
        if (budget > 80 && tpl.isHasWalkInCloset()) {
            pts += 2;
            matchedRules.add("Walk-in closet matches luxury budget enablement");
        }
        // 17. Budget > 80L and Home office
        if (budget > 80 && tpl.isHasHomeOffice()) {
            pts += 1;
            matchedRules.add("Home office provision supported by premium budget");
        }
        // 18. Budget > 80L generic material advice
        if (budget > 80) {
            advice.add("Premium imported materials and custom woodwork recommended for luxury feel");
        }
        // 19. Budget > 100L IoT smart home integration
        if (budget > 100) {
            pts += 1;
            matchedRules.add("Budget supports integrated smart home automation");
            tips.add("Smart home integration (automated lighting, security, HVAC) is highly feasible within your budget");
        }
        // 20. Budget > 100L Media Room / Theatre
        if (budget > 100) {
            pts += 1;
            matchedRules.add("Dedicated home theatre setup recommended for premium layout");
            tips.add("Home theatre setup or soundproof media room recommended in upper floor designs");
        }

        return pts;
    }

    private int evaluateFamilySizeRules(HouseRequirement req, FloorPlanTemplate tpl, List<String> matchedRules, List<String> tips, List<String> advice) {
        int pts = 0;
        int family = req.getFamilySize();
        int bed = tpl.getBedrooms();
        int bath = tpl.getBathrooms();

        // 21. Family size <= 2 AND bedrooms <= 2
        if (family <= 2 && bed <= 2) {
            pts += 3;
            matchedRules.add("1-2 BHK is highly efficient for single/couple occupancy");
        }
        // 22. Family size 3-4 AND bedrooms == 2
        if (family >= 3 && family <= 4 && bed == 2) {
            pts += 3;
            matchedRules.add("2 BHK matches standard nuclear family needs (3-4 members)");
        }
        // 23. Family size 4-5 AND bedrooms == 3
        if (family >= 4 && family <= 5 && bed == 3) {
            pts += 3;
            matchedRules.add("3 BHK matches family size (4-5 members)");
        }
        // 24. Family size > 5 AND bedrooms >= 3
        if (family > 5 && bed >= 3) {
            pts += 2;
            matchedRules.add("3+ BHK fits larger family requirements (> 5 members)");
        }
        // 25. Family size > 5 AND bathrooms >= 2
        if (family > 5 && bath >= 2) {
            pts += 2;
            matchedRules.add("Sufficient bathroom count (2+) for large family size");
        }
        // 26. Family size > 5 and dining advice
        if (family > 5) {
            pts += 1;
            tips.add("A large dining area and breakfast counter is essential to prevent kitchen crowding");
        }
        // 27. Family size > 5 and utility space
        if (family > 5) {
            tips.add("Dedicated utility/laundry area is highly recommended to manage household chores");
        }
        // 28. Family size > 7 and vertical expansion
        if (family > 7) {
            pts += 1;
            tips.add("Future vertical expansion is strongly advised. Plan for column starter bars");
        }

        return pts;
    }

    private int evaluateStyleRules(HouseRequirement req, FloorPlanTemplate tpl, List<String> matchedRules, List<String> tips, List<String> advice) {
        int pts = 0;
        String kitchenPref = req.getKitchenPreference();
        String style = tpl.getStyle();
        String direction = req.getFacingDirection();

        // 29. KitchenPref = MODERN
        if ("MODERN".equalsIgnoreCase(kitchenPref)) {
            tips.add("Island kitchen layout with sleek handleless cabinets and built-in appliances recommended");
            if (tpl.isOpenKitchen()) {
                pts += 2;
                matchedRules.add("Modern kitchen choice matches template's open-kitchen layout");
            }
        }
        // 30. KitchenPref = TRADITIONAL
        if ("TRADITIONAL".equalsIgnoreCase(kitchenPref)) {
            tips.add("Closed kitchen with a separate utility zone, wet-area, and spice pantry");
            if (!tpl.isOpenKitchen()) {
                pts += 2;
                matchedRules.add("Traditional style matches template's closed kitchen partition");
            }
        }
        // 31. KitchenPref = LUXURY
        if ("LUXURY".equalsIgnoreCase(kitchenPref)) {
            tips.add("Double sink, quartz countertops, premium built-in oven, and wine cooler compartment");
            pts += 2;
            matchedRules.add("Luxury kitchen guidelines applied");
        }
        // 32. Template style matches budget/area suggestion
        if (("COMPACT".equalsIgnoreCase(style) && req.getPlotArea() < 800) ||
            ("LUXURY".equalsIgnoreCase(style) && req.getBudget() > 80) ||
            ("VILLA".equalsIgnoreCase(style) && req.getPlotArea() > 1800)) {
            pts += 3;
            matchedRules.add("Template design style matches layout constraints");
        }
        // 33. Facing direction = NORTH
        if ("NORTH".equalsIgnoreCase(direction)) {
            tips.add("North-facing design: Maximize window sizing on the north walls to gather cool, ambient daylight");
            pts += 2;
            matchedRules.add("North-facing entrance light optimization matched");
        }
        // 34. Facing direction = EAST
        if ("EAST".equalsIgnoreCase(direction)) {
            tips.add("East-facing entrance is Vastu-compliant. Keep lobby open for morning light");
            pts += 2;
            matchedRules.add("East-facing Vastu rules matched");
        }
        // 35. Facing direction = SOUTH
        if ("SOUTH".equalsIgnoreCase(direction)) {
            tips.add("South-facing: Add deep overhangs or pergolas on the south facade to screen hot afternoon solar rays");
            pts += 1;
            matchedRules.add("South-facing thermal mitigation plan matching");
        }
        // 36. Facing direction = WEST
        if ("WEST".equalsIgnoreCase(direction)) {
            tips.add("West-facing: Block direct heat with a double wall or wardrobe buffer on the western side");
            pts += 1;
            matchedRules.add("West-facing heat insulation plan matching");
        }

        return pts;
    }

    private int evaluateFeatureRules(HouseRequirement req, FloorPlanTemplate tpl, List<String> matchedRules, List<String> tips, List<String> advice) {
        int pts = 0;

        // 37. Parking
        if (req.isHasParking() && tpl.isHasParking()) {
            pts += 3;
            matchedRules.add("Dedicated parking driveway requirements met by template design");
        }
        // 38. Garden
        if (req.isHasGarden() && tpl.isHasGarden()) {
            pts += 3;
            matchedRules.add("Landscaped garden requirements met by template design");
            tips.add("Arrange the garden on the North-East corner for maximum morning solar exposure");
        }
        // 39. Balcony
        if (req.isHasBalcony() && tpl.isHasBalcony()) {
            pts += 3;
            matchedRules.add("Outdoor balcony requirements met by template design");
            tips.add("Incorporate high glass railings to maintain unrestricted exterior views");
        }
        // 40. Future Expansion
        if (req.isFutureExpansion()) {
            pts += 2;
            tips.add("Use structural steel column reinforcement designed to bear another story");
        }
        // 41. Future Expansion AND Area > 1500
        if (req.isFutureExpansion() && req.getPlotArea() > 1500) {
            pts += 1;
            tips.add("Terrace deck can be converted to an entertainment lounge in Phase 2 expansion");
        }
        // 42. Future Expansion AND Budget > 60L
        if (req.isFutureExpansion() && req.getBudget() > 60) {
            pts += 1;
            tips.add("Construct basement now if local soil permits. Extremely cost-effective for expansion storage");
        }
        // 43. Balcony AND floors > 1
        if (req.isHasBalcony() && tpl.getFloors() > 1) {
            pts += 2;
            tips.add("A Juliet balcony on the first floor adds visual appeal and great ventilation to the upper master suite");
        }

        return pts;
    }

    private int evaluateCompositeRules(HouseRequirement req, FloorPlanTemplate tpl, List<String> matchedRules, List<String> tips, List<String> advice) {
        int pts = 0;
        double budget = req.getBudget();
        double area = req.getPlotArea();
        int family = req.getFamilySize();

        // 44. Budget > 60L AND Area > 1500
        if (budget > 60 && area > 1500) {
            pts += 2;
            tips.add("Structured Cat-6 ethernet cabling is recommended for complete IoT coverage");
        }
        // 45. Family size > 4 AND floors > 1
        if (family > 4 && tpl.getFloors() > 1) {
            pts += 2;
            tips.add("Situate the staircase in a central foyer to minimize cross-traffic disturbances");
        }
        // 46. Budget > 40L AND KitchenPref = LUXURY
        if (budget > 40 && "LUXURY".equalsIgnoreCase(req.getKitchenPreference())) {
            pts += 2;
            tips.add("Dual-kitchen design: A visible modern dry kitchen plus a hidden wet kitchen for heavy cooking");
        }
        // 47. Area < 800 AND Family size > 4
        if (area < 800 && family > 4) {
            pts += 1;
            advice.add("Vertical duplex design is highly recommended for small plots to house large families comfortably");
        }
        // 48. Family size <= 2 AND Budget > 50L
        if (family <= 2 && budget > 50) {
            pts += 2;
            tips.add("Ultra-modern spacious master studio layout with an integrated walk-in wardrobe and open deck");
        }
        // 49. Area > 1800 AND Budget > 80L
        if (area > 1800 && budget > 80) {
            pts += 1;
            tips.add("Provision an outdoor swimming pool or plunge pool next to the deck veranda");
        }
        // 50. Future expansion AND Budget > 70L
        if (req.isFutureExpansion() && budget > 70) {
            pts += 2;
            tips.add("Modular partition walls can be easily relocated in future expansion phases");
        }
        // 51. Area > 1000 AND floors >= 2
        if (area > 1000 && tpl.getFloors() >= 2) {
            pts += 1;
            tips.add("Duplex living: double height ceiling in living room enhances natural light significantly");
        }
        // 52. Budget < 30L AND family size > 4
        if (budget < 30 && family > 4) {
            pts += 1;
            advice.add("Economy load-bearing brick wall layout offers the lowest cost per square foot for large families");
        }
        // 53. Area > 2000 AND Budget > 120L
        if (area > 2000 && budget > 120) {
            pts += 1;
            tips.add("Incorporate high-end glass facade panels and custom stone pillars for premium exterior styling");
        }

        return pts;
    }
}
