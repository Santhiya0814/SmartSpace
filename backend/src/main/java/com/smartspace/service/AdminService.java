package com.smartspace.service;

import com.smartspace.dto.request.FloorPlanTemplateRequest;
import com.smartspace.dto.response.AdminDashboardResponse;
import com.smartspace.dto.response.FloorPlanTemplateResponse;
import com.smartspace.dto.response.RecommendationResponse;
import com.smartspace.exception.ResourceNotFoundException;
import com.smartspace.model.FloorPlanTemplate;
import com.smartspace.model.Recommendation;
import com.smartspace.repository.FloorPlanTemplateRepository;
import com.smartspace.repository.RecommendationRepository;
import com.smartspace.repository.SavedDesignRepository;
import com.smartspace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service class for handling admin-related business operations.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AdminService {

    private final FloorPlanTemplateRepository floorPlanTemplateRepository;
    private final UserRepository userRepository;
    private final RecommendationRepository recommendationRepository;
    private final SavedDesignRepository savedDesignRepository;

    /**
     * Aggregates statistics for the admin dashboard dashboard overview.
     */
    public AdminDashboardResponse getDashboardStats() {
        log.info("Aggregating dashboard statistics for admin");

        long totalUsers = userRepository.count();
        long totalRecommendations = recommendationRepository.count();
        long totalSavedDesigns = savedDesignRepository.count();
        long totalTemplates = floorPlanTemplateRepository.count();

        // Calculate popular styles breakdown
        List<Recommendation> recommendations = recommendationRepository.findAll();
        Map<String, Long> popularStyles = recommendations.stream()
                .filter(rec -> rec.getStyleRecommendation() != null)
                .collect(Collectors.groupingBy(Recommendation::getStyleRecommendation, Collectors.counting()));

        // Ensure all styles are present with at least 0 count
        String[] styles = {"COMPACT", "MODERN", "LUXURY", "TRADITIONAL", "VILLA"};
        for (String style : styles) {
            popularStyles.putIfAbsent(style, 0L);
        }

        // Get 5 recent recommendations
        List<FloorPlanTemplate> templates = floorPlanTemplateRepository.findAll();
        List<RecommendationResponse> recent = recommendations.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(5)
                .map(rec -> mapToResponse(rec, templates))
                .collect(Collectors.toList());

        return AdminDashboardResponse.builder()
                .totalUsers(totalUsers)
                .totalRecommendations(totalRecommendations)
                .totalSavedDesigns(totalSavedDesigns)
                .totalTemplates(totalTemplates)
                .popularStyles(popularStyles)
                .recentRecommendations(recent)
                .build();
    }

    /**
     * Returns all floor plan templates in the catalog.
     */
    public List<FloorPlanTemplateResponse> getAllTemplates() {
        log.info("Retrieving all templates for admin");
        return floorPlanTemplateRepository.findAll().stream()
                .map(this::mapToTemplateResponse)
                .collect(Collectors.toList());
    }

    /**
     * Creates a new floor plan template.
     */
    public FloorPlanTemplateResponse createTemplate(FloorPlanTemplateRequest request) {
        log.info("Creating a new floor plan template: {}", request.getTemplateName());

        FloorPlanTemplate template = FloorPlanTemplate.builder()
                .name(request.getTemplateName())
                .description(request.getDescription())
                .style(request.getStyle().toUpperCase())
                .bedrooms(request.getBedrooms())
                .bathrooms(request.getBathrooms())
                .floors(request.getFloors() != null ? request.getFloors() : 1)
                .estimatedCostMin(request.getEstimatedCostMin())
                .estimatedCostMax(request.getEstimatedCostMax())
                .hasParking(request.isHasParking())
                .hasGarden(request.isHasGarden())
                .hasBalcony(request.isHasBalcony())
                .hasWalkInCloset(request.isHasWalkInCloset())
                .hasHomeOffice(request.isHasHomeOffice())
                .minPlotArea(request.getMinArea())
                .maxPlotArea(request.getMaxArea())
                .builtUpArea(request.getMinArea() * 0.85) // rough approximation
                .floorPlanImageUrl(request.getImageUrl())
                .threeDViewUrl("") // empty for now
                .tags(request.getTags())
                .features(request.getFeatures())
                .spaceOptimizationTips(request.getSpaceOptimizationTips())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        FloorPlanTemplate saved = floorPlanTemplateRepository.save(template);
        log.info("Created template with ID: {}", saved.getId());
        return mapToTemplateResponse(saved);
    }

    /**
     * Updates an existing template.
     */
    public FloorPlanTemplateResponse updateTemplate(String id, FloorPlanTemplateRequest request) {
        log.info("Updating template ID: {}", id);

        FloorPlanTemplate tpl = floorPlanTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FloorPlanTemplate", "id", id));

        tpl.setName(request.getTemplateName());
        tpl.setDescription(request.getDescription());
        tpl.setStyle(request.getStyle().toUpperCase());
        tpl.setBedrooms(request.getBedrooms());
        tpl.setBathrooms(request.getBathrooms());
        tpl.setFloors(request.getFloors() != null ? request.getFloors() : 1);
        tpl.setEstimatedCostMin(request.getEstimatedCostMin());
        tpl.setEstimatedCostMax(request.getEstimatedCostMax());
        tpl.setHasParking(request.isHasParking());
        tpl.setHasGarden(request.isHasGarden());
        tpl.setHasBalcony(request.isHasBalcony());
        tpl.setHasWalkInCloset(request.isHasWalkInCloset());
        tpl.setHasHomeOffice(request.isHasHomeOffice());
        tpl.setMinPlotArea(request.getMinArea());
        tpl.setMaxPlotArea(request.getMaxArea());
        tpl.setBuiltUpArea(request.getMinArea() * 0.85);
        tpl.setFloorPlanImageUrl(request.getImageUrl());
        tpl.setTags(request.getTags());
        tpl.setFeatures(request.getFeatures());
        tpl.setSpaceOptimizationTips(request.getSpaceOptimizationTips());
        tpl.setUpdatedAt(Instant.now());

        FloorPlanTemplate updated = floorPlanTemplateRepository.save(tpl);
        log.info("Updated template ID: {}", updated.getId());
        return mapToTemplateResponse(updated);
    }

    /**
     * Deletes a template.
     */
    public void deleteTemplate(String id) {
        log.info("Deleting template ID: {}", id);
        FloorPlanTemplate tpl = floorPlanTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FloorPlanTemplate", "id", id));
        floorPlanTemplateRepository.delete(tpl);
        log.info("Deleted template ID: {}", id);
    }

    private FloorPlanTemplateResponse mapToTemplateResponse(FloorPlanTemplate tpl) {
        LocalDateTime created = tpl.getCreatedAt() != null ?
                LocalDateTime.ofInstant(tpl.getCreatedAt(), ZoneId.systemDefault()) : LocalDateTime.now();
        LocalDateTime updated = tpl.getUpdatedAt() != null ?
                LocalDateTime.ofInstant(tpl.getUpdatedAt(), ZoneId.systemDefault()) : LocalDateTime.now();

        return FloorPlanTemplateResponse.builder()
                .id(tpl.getId())
                .templateName(tpl.getName())
                .style(tpl.getStyle())
                .minArea(tpl.getMinPlotArea())
                .maxArea(tpl.getMaxPlotArea())
                .bedrooms(tpl.getBedrooms())
                .bathrooms(tpl.getBathrooms())
                .floors(tpl.getFloors())
                .hasParking(tpl.isHasParking())
                .hasGarden(tpl.isHasGarden())
                .hasBalcony(tpl.isHasBalcony())
                .hasWalkInCloset(tpl.isHasWalkInCloset())
                .hasHomeOffice(tpl.isHasHomeOffice())
                .estimatedCostMin(tpl.getEstimatedCostMin())
                .estimatedCostMax(tpl.getEstimatedCostMax())
                .description(tpl.getDescription())
                .features(tpl.getFeatures())
                .spaceOptimizationTips(tpl.getSpaceOptimizationTips())
                .imageUrl(tpl.getFloorPlanImageUrl())
                .tags(tpl.getTags())
                .createdAt(created)
                .updatedAt(updated)
                .build();
    }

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
                .build();
    }
}
