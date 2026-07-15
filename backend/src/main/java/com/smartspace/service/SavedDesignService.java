package com.smartspace.service;

import com.smartspace.dto.request.LayoutUpdateRequest;
import com.smartspace.dto.request.SaveDesignRequest;
import com.smartspace.exception.DuplicateResourceException;
import com.smartspace.exception.ResourceNotFoundException;
import com.smartspace.model.FloorPlanTemplate;
import com.smartspace.model.Recommendation;
import com.smartspace.model.Room;
import com.smartspace.model.SavedDesign;
import com.smartspace.repository.FloorPlanTemplateRepository;
import com.smartspace.repository.RecommendationRepository;
import com.smartspace.repository.SavedDesignRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing bookmarked/saved designs.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SavedDesignService {

    private final SavedDesignRepository savedDesignRepository;
    private final RecommendationRepository recommendationRepository;
    private final FloorPlanTemplateRepository floorPlanTemplateRepository;

    /**
     * Saves a design based on a previously generated recommendation.
     *
     * @param userId  the user saving the design
     * @param request save request details (recommendationId, notes, tags)
     * @return the saved design document
     */
    public SavedDesign saveDesign(String userId, SaveDesignRequest request) {
        log.info("Saving design for user: {} (recommendationId: {})", userId, request.getRecommendationId());

        if (savedDesignRepository.existsByUserIdAndRecommendationId(userId, request.getRecommendationId())) {
            log.warn("Design already saved for user: {} (recommendationId: {})", userId, request.getRecommendationId());
            throw new DuplicateResourceException("SavedDesign", "recommendationId", request.getRecommendationId());
        }

        Recommendation rec = recommendationRepository.findById(request.getRecommendationId())
                .filter(r -> r.getUserId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation", "id", request.getRecommendationId()));

        FloorPlanTemplate template = floorPlanTemplateRepository.findById(rec.getRecommendedTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("FloorPlanTemplate", "id", rec.getRecommendedTemplateId()));

        SavedDesign design = SavedDesign.builder()
                .userId(userId)
                .recommendationId(rec.getId())
                .templateName(rec.getRecommendedTemplateName())
                .style(rec.getStyleRecommendation())
                .score(rec.getScore())
                .notes(request.getNotes())
                .tags(request.getTags())
                .requirement(rec.getRequirement())
                .estimatedCost(rec.getEstimatedCost())
                .imageUrl(template.getFloorPlanImageUrl())
                .rooms(rec.getRooms())
                .vastuScore(rec.getVastuScore())
                .ventilationScore(rec.getVentilationScore())
                .spaceUtilization(rec.getSpaceUtilization())
                .naturalLightScore(rec.getNaturalLightScore())
                .privacyScore(rec.getPrivacyScore())
                .accessibilityScore(rec.getAccessibilityScore())
                .constructionCostPerSqft(rec.getConstructionCostPerSqft())
                .savedAt(LocalDateTime.now())
                .build();

        SavedDesign saved = savedDesignRepository.save(design);
        log.info("Successfully saved design: {} for user: {}", saved.getId(), userId);
        return saved;
    }

    /**
     * Updates the room layout of a saved design, preserving version history.
     */
    public SavedDesign updateLayout(String userId, String designId, LayoutUpdateRequest request) {
        SavedDesign design = savedDesignRepository.findByUserIdAndId(userId, designId)
                .orElseThrow(() -> new ResourceNotFoundException("SavedDesign", "id", designId));

        if (design.getRooms() != null && !design.getRooms().isEmpty()) {
            List<List<Room>> history = design.getVersionHistory() != null
                    ? new ArrayList<>(design.getVersionHistory()) : new ArrayList<>();
            history.add(design.getRooms());
            design.setVersionHistory(history);
        }

        design.setRooms(request.getRooms());
        design.setVastuScore(request.getVastuScore());
        design.setVentilationScore(request.getVentilationScore());
        design.setSpaceUtilization(request.getSpaceUtilization());
        design.setNaturalLightScore(request.getNaturalLightScore());
        design.setPrivacyScore(request.getPrivacyScore());
        design.setAccessibilityScore(request.getAccessibilityScore());
        design.setConstructionCostPerSqft(request.getConstructionCostPerSqft());
        return savedDesignRepository.save(design);
    }

    /**
     * Retrieves a single saved design by ID for a user.
     */
    public SavedDesign getById(String userId, String designId) {
        return savedDesignRepository.findByUserIdAndId(userId, designId)
                .orElseThrow(() -> new ResourceNotFoundException("SavedDesign", "id", designId));
    }

    /**
     * Retrieves all saved designs for a user.
     */
    public List<SavedDesign> getSavedDesigns(String userId) {
        log.info("Retrieving all saved designs for user: {}", userId);
        return savedDesignRepository.findByUserIdOrderBySavedAtDesc(userId);
    }

    /**
     * Deletes a saved design.
     */
    public void deleteSavedDesign(String userId, String designId) {
        log.info("Deleting saved design: {} for user: {}", designId, userId);

        SavedDesign design = savedDesignRepository.findByUserIdAndId(userId, designId)
                .orElseThrow(() -> new ResourceNotFoundException("SavedDesign", "id", designId));

        savedDesignRepository.delete(design);
        log.info("Successfully deleted saved design: {} for user: {}", designId, userId);
    }

    /**
     * Duplicates an existing saved design.
     */
    public SavedDesign duplicateDesign(String userId, String designId) {
        log.info("Duplicating saved design: {} for user: {}", designId, userId);
        SavedDesign original = getById(userId, designId);

        List<Room> copiedRooms = new ArrayList<>();
        if (original.getRooms() != null) {
            for (Room r : original.getRooms()) {
                copiedRooms.add(Room.builder()
                        .name(r.getName())
                        .x(r.getX())
                        .y(r.getY())
                        .width(r.getWidth())
                        .height(r.getHeight())
                        .area(r.getArea())
                        .color(r.getColor())
                        .doors(r.getDoors())
                        .windows(r.getWindows())
                        .rotation(r.getRotation())
                        .wallThickness(r.getWallThickness())
                        .floorType(r.getFloorType())
                        .ceilingHeight(r.getCeilingHeight())
                        .locked(r.isLocked())
                        .zIndex(r.getZIndex())
                        .widthFt(r.getWidthFt())
                        .heightFt(r.getHeightFt())
                        .build());
            }
        }

        SavedDesign duplicate = SavedDesign.builder()
                .userId(userId)
                .recommendationId(original.getRecommendationId())
                .templateName(original.getTemplateName() + " - Copy")
                .style(original.getStyle())
                .score(original.getScore())
                .notes(original.getNotes())
                .tags(original.getTags() != null ? new ArrayList<>(original.getTags()) : new ArrayList<>())
                .requirement(original.getRequirement())
                .estimatedCost(original.getEstimatedCost())
                .imageUrl(original.getImageUrl())
                .rooms(copiedRooms)
                .vastuScore(original.getVastuScore())
                .ventilationScore(original.getVentilationScore())
                .spaceUtilization(original.getSpaceUtilization())
                .naturalLightScore(original.getNaturalLightScore())
                .privacyScore(original.getPrivacyScore())
                .accessibilityScore(original.getAccessibilityScore())
                .constructionCostPerSqft(original.getConstructionCostPerSqft())
                .savedAt(LocalDateTime.now())
                .build();

        return savedDesignRepository.save(duplicate);
    }
}
