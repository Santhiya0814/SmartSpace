package com.smartspace.controller;

import com.smartspace.dto.request.HouseRequirementRequest;
import com.smartspace.dto.response.ApiResponse;
import com.smartspace.dto.response.RecommendationResponse;
import com.smartspace.security.UserPrincipal;
import com.smartspace.service.RecommendationService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for floor plan recommendation operations.
 *
 * <p>Provides endpoints for generating AI-powered floor plan recommendations
 * based on user requirements, viewing recommendation history, and retrieving
 * individual recommendations by ID.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/recommendation")
@Slf4j
public class RecommendationController {

    private final RecommendationService recommendationService;

    /**
     * Constructs the RecommendationController with required dependencies.
     *
     * @param recommendationService the recommendation service
     */
    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    /**
     * Generates floor plan recommendations based on user requirements.
     *
     * <p>Accepts house requirements such as area, budget, number of bedrooms,
     * preferred style, and additional features, then returns a list of
     * matching floor plan recommendations ranked by relevance.</p>
     *
     * @param principal the authenticated user's security principal
     * @param request   the house requirement request with user preferences
     * @return ResponseEntity with a list of recommended floor plans
     */
    @PostMapping
    public ResponseEntity<ApiResponse<List<RecommendationResponse>>> generate(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody HouseRequirementRequest request) {
        log.info("Generating recommendations for user: {}", principal.getId());
        List<RecommendationResponse> recommendations =
                recommendationService.generateRecommendation(principal.getId(), request);
        log.info("Generated {} recommendations for user: {}",
                recommendations.size(), principal.getId());
        return ResponseEntity.ok(ApiResponse.success(recommendations));
    }

    /**
     * Retrieves the recommendation history for the authenticated user.
     *
     * <p>Returns all previously generated recommendations for the current user,
     * ordered by creation date (most recent first).</p>
     *
     * @param principal the authenticated user's security principal
     * @return ResponseEntity with a list of past recommendations
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<RecommendationResponse>>> getHistory(
            @AuthenticationPrincipal UserPrincipal principal) {
        log.info("Fetching recommendation history for user: {}", principal.getId());
        List<RecommendationResponse> history =
                recommendationService.getRecommendationHistory(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    /**
     * Retrieves a specific recommendation by its ID.
     *
     * <p>Returns the full details of a single recommendation. The recommendation
     * must belong to the authenticated user.</p>
     *
     * @param principal the authenticated user's security principal
     * @param id        the recommendation ID
     * @return ResponseEntity with the requested recommendation
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecommendationResponse>> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        log.info("Fetching recommendation {} for user: {}", id, principal.getId());
        RecommendationResponse recommendation =
                recommendationService.getRecommendationById(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(recommendation));
    }
}
