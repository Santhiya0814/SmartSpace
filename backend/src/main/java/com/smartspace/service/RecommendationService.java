package com.smartspace.service;

import com.smartspace.dto.request.HouseRequirementRequest;
import com.smartspace.dto.response.RecommendationResponse;
import com.smartspace.engine.EngineResult;
import com.smartspace.engine.FloorPlanGenerator;
import com.smartspace.engine.RecommendationEngine;
import com.smartspace.exception.ResourceNotFoundException;
import com.smartspace.model.CostEstimate;
import com.smartspace.model.FloorPlanTemplate;
import com.smartspace.model.HouseRequirement;
import com.smartspace.model.BuiltUpAreaBreakdown;
import com.smartspace.model.Recommendation;
import com.smartspace.model.Room;
import com.smartspace.repository.FloorPlanTemplateRepository;
import com.smartspace.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsible for generating, storing, and retrieving
 * floor-plan recommendations.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RecommendationService {

    private static final int TOP_N = 5;

    private final RecommendationRepository recommendationRepository;
    private final FloorPlanTemplateRepository floorPlanTemplateRepository;
    private final RecommendationEngine recommendationEngine;
    private final FloorPlanGenerator floorPlanGenerator;
    private final SpaceEstimationService spaceEstimationService;

    /**
     * Generates personalised floor-plan recommendations for a user.
     *
     * @param userId  the authenticated user's ID
     * @param request the house-requirement payload
     * @return a list of the top {@value #TOP_N} {@link RecommendationResponse} DTOs
     */
    public List<RecommendationResponse> generateRecommendation(String userId,
                                                                HouseRequirementRequest request) {
        log.info("Generating recommendations for user: {}", userId);

        // 1. Convert request DTO → domain model
        HouseRequirement requirement = mapToHouseRequirement(request);
        log.debug("House requirement built: plotArea={}, budget={}, familySize={}",
                requirement.getPlotArea(), requirement.getBudget(), requirement.getFamilySize());

        // 2. Load all available templates
        List<FloorPlanTemplate> templates = floorPlanTemplateRepository.findAll();
        log.info("Total floor plan templates available: {}", templates.size());

        if (templates.isEmpty()) {
            log.warn("No floor plan templates found in database");
            return List.of();
        }

        // 3. Score each template and build Recommendation models
        List<Recommendation> scoredRecommendations = templates.stream()
                .map(template -> {
                    // Generate rooms first so builtUpArea and costPerSqft are real values
                    List<Room> rooms = floorPlanGenerator.generate(template, requirement);
                    SpaceEstimationService.SpaceMetrics metrics = spaceEstimationService.compute(rooms, requirement);

                    BuiltUpAreaBreakdown breakdown = floorPlanGenerator.computeBuiltUpArea(requirement, template);
                    EngineResult result = recommendationEngine.evaluate(
                            requirement, template, breakdown, metrics.getConstructionCostPerSqft());
                    log.debug("Template '{}' scored: {}, builtUpArea: {}, costPerSqft: {}",
                            template.getName(), result.getScore(), result.getBuiltUpArea(), metrics.getConstructionCostPerSqft());

                    return Recommendation.builder()
                            .userId(userId)
                            .requirement(requirement)
                            .recommendedTemplateId(template.getId())
                            .recommendedTemplateName(template.getName())
                            .score(result.getScore())
                            .matchedRules(result.getMatchedRules())
                            .spaceUtilizationTips(result.getSpaceUtilizationTips())
                            .constructionAdvice(result.getConstructionAdvice())
                            .estimatedCost(CostEstimate.builder()
                                    .min(result.getEstimatedCostMin())
                                    .max(result.getEstimatedCostMax())
                                    .currency("INR")
                                    .build())
                            .futureExpansionAdvice(result.getFutureExpansionAdvice())
                            .styleRecommendation(result.getRecommendedStyle())
                            .layoutSummary(result.getLayoutSummary())
                            .rooms(rooms)
                            .vastuScore(metrics.getVastuScore())
                            .ventilationScore(metrics.getVentilationScore())
                            .spaceUtilization(metrics.getSpaceUtilization())
                            .naturalLightScore(metrics.getNaturalLightScore())
                            .privacyScore(metrics.getPrivacyScore())
                            .accessibilityScore(metrics.getAccessibilityScore())
                            .constructionCostPerSqft(metrics.getConstructionCostPerSqft())
                            .builtUpArea(result.getBuiltUpArea())
                            .createdAt(LocalDateTime.now())
                            .build();
                })
                .sorted(Comparator.comparingInt(Recommendation::getScore).reversed())
                .limit(TOP_N)
                .collect(Collectors.toList());

        // 4. Persist top-N recommendations
        List<Recommendation> saved = recommendationRepository.saveAll(scoredRecommendations);
        log.info("Saved {} recommendations for user: {}", saved.size(), userId);

        // 5. Map to response DTOs
        return saved.stream()
                .map(rec -> mapToResponse(rec, templates))
                .collect(Collectors.toList());
    }

    /**
     * Returns the full recommendation history for a user, ordered by
     * creation date (newest first).
     *
     * @param userId the authenticated user's ID
     * @return list of {@link RecommendationResponse} DTOs
     */
    public List<RecommendationResponse> getRecommendationHistory(String userId) {
        log.info("Fetching recommendation history for user: {}", userId);

        List<Recommendation> recommendations =
                recommendationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        log.info("Found {} recommendations for user: {}", recommendations.size(), userId);

        List<FloorPlanTemplate> templates = floorPlanTemplateRepository.findAll();

        return recommendations.stream()
                .map(rec -> mapToResponse(rec, templates))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single recommendation by its ID, ensuring it belongs to
     * the requesting user.
     *
     * @param userId the authenticated user's ID
     * @param id     the recommendation document ID
     * @return the matching {@link RecommendationResponse}
     * @throws ResourceNotFoundException if the recommendation is not found
     *                                   or does not belong to the user
     */
    public RecommendationResponse getRecommendationById(String userId, String id) {
        log.info("Fetching recommendation {} for user: {}", id, userId);

        Recommendation recommendation = recommendationRepository.findById(id)
                .filter(rec -> rec.getUserId().equals(userId))
                .orElseThrow(() -> {
                    log.warn("Recommendation not found — id: {}, userId: {}", id, userId);
                    return new ResourceNotFoundException("Recommendation", "id", id);
                });

        log.debug("Recommendation retrieved: templateName={}, score={}",
                recommendation.getRecommendedTemplateName(), recommendation.getScore());

        List<FloorPlanTemplate> templates = floorPlanTemplateRepository.findAll();

        return mapToResponse(recommendation, templates);
    }

    // ──────────────────────────────────────────────
    //  Private helpers
    // ──────────────────────────────────────────────

    /**
     * Converts a {@link HouseRequirementRequest} DTO into the
     * {@link HouseRequirement} domain model.
     */
    private HouseRequirement mapToHouseRequirement(HouseRequirementRequest request) {
        return HouseRequirement.builder()
                .plotArea(request.getPlotArea())
                .budget(request.getBudget())
                .bhkType(request.getBhkType())
                .familySize(request.getFamilySize())
                .bathrooms(request.getBathrooms())
                .floors(request.getFloors())
                .hasParking(request.isHasParking())
                .hasGarden(request.isHasGarden())
                .hasBalcony(request.isHasBalcony())
                .kitchenPreference(request.getKitchenPreference())
                .facingDirection(request.getFacingDirection())
                .futureExpansion(request.isFutureExpansion())
                .specialRequirements(request.getSpecialRequirements())
                .build();
    }

    /**
     * Maps a persisted {@link Recommendation} document to a
     * {@link RecommendationResponse} DTO.
     */
    private RecommendationResponse mapToResponse(Recommendation rec, List<FloorPlanTemplate> templates) {
        String imageUrl = "";
        if (templates != null) {
            imageUrl = templates.stream()
                    .filter(t -> t.getId().equals(rec.getRecommendedTemplateId()))
                    .map(FloorPlanTemplate::getFloorPlanImageUrl)
                    .findFirst()
                    .orElse("");
        }

        double costMin = rec.getEstimatedCost() != null ? rec.getEstimatedCost().getMin() : 0.0;
        double costMax = rec.getEstimatedCost() != null ? rec.getEstimatedCost().getMax() : 0.0;

        return RecommendationResponse.builder()
                .id(rec.getId())
                .templateName(rec.getRecommendedTemplateName())
                .templateId(rec.getRecommendedTemplateId())
                .score(rec.getScore())
                .style(rec.getStyleRecommendation())
                .matchedRules(rec.getMatchedRules())
                .spaceUtilizationTips(rec.getSpaceUtilizationTips())
                .constructionAdvice(rec.getConstructionAdvice())
                .estimatedCostMin(costMin)
                .estimatedCostMax(costMax)
                .futureExpansionAdvice(rec.getFutureExpansionAdvice())
                .layoutSummary(rec.getLayoutSummary())
                .imageUrl(imageUrl)
                .createdAt(rec.getCreatedAt())
                .rooms(rec.getRooms())
                .vastuScore(rec.getVastuScore())
                .ventilationScore(rec.getVentilationScore())
                .spaceUtilization(rec.getSpaceUtilization())
                .naturalLightScore(rec.getNaturalLightScore())
                .privacyScore(rec.getPrivacyScore())
                .accessibilityScore(rec.getAccessibilityScore())
                .constructionCostPerSqft(rec.getConstructionCostPerSqft())
                .builtUpArea(rec.getBuiltUpArea())
                .build();
    }
}
