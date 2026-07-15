package com.smartspace.controller;

import com.smartspace.dto.request.SaveDesignRequest;
import com.smartspace.dto.request.LayoutUpdateRequest;
import com.smartspace.dto.response.ApiResponse;
import com.smartspace.model.SavedDesign;
import com.smartspace.security.UserPrincipal;
import com.smartspace.service.SavedDesignService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for managing saved floor plan designs.
 *
 * <p>Provides endpoints for saving recommended floor plan designs to
 * the user's collection, retrieving all saved designs, and removing
 * designs from the saved collection.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/saved")
@Slf4j
public class SavedDesignController {

    private final SavedDesignService savedDesignService;

    /**
     * Constructs the SavedDesignController with required dependencies.
     *
     * @param savedDesignService the saved design service
     */
    public SavedDesignController(SavedDesignService savedDesignService) {
        this.savedDesignService = savedDesignService;
    }

    /**
     * Saves a floor plan design to the user's collection.
     *
     * <p>Allows the authenticated user to bookmark/save a recommended
     * floor plan design for future reference.</p>
     *
     * @param principal the authenticated user's security principal
     * @param request   the save design request with design details
     * @return ResponseEntity with CREATED status and the saved design
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SavedDesign>> save(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SaveDesignRequest request) {
        log.info("Saving design for user: {}", principal.getId());
        SavedDesign savedDesign = savedDesignService.saveDesign(principal.getId(), request);
        log.info("Design saved successfully with ID: {} for user: {}",
                savedDesign.getId(), principal.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(savedDesign));
    }

    /**
     * Retrieves a single saved design by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SavedDesign>> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        SavedDesign design = savedDesignService.getById(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(design));
    }

    /**
     * Retrieves all saved designs for the authenticated user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<SavedDesign>>> getAll(
            @AuthenticationPrincipal UserPrincipal principal) {
        log.info("Fetching all saved designs for user: {}", principal.getId());
        List<SavedDesign> savedDesigns = savedDesignService.getSavedDesigns(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(savedDesigns));
    }

    /**
     * Updates the room layout of a saved design (after interactive editing).
     */
    @PutMapping("/{id}/layout")
    public ResponseEntity<ApiResponse<SavedDesign>> updateLayout(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @RequestBody LayoutUpdateRequest request) {
        log.info("Updating layout for saved design {} by user: {}", id, principal.getId());
        SavedDesign updated = savedDesignService.updateLayout(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    /**
     * Deletes a saved design from the user's collection.
     *
     * <p>Removes the specified saved design. The design must belong to
     * the authenticated user.</p>
     *
     * @param principal the authenticated user's security principal
     * @param id        the saved design ID to delete
     * @return ResponseEntity with OK status and no content body
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        log.info("Deleting saved design {} for user: {}", id, principal.getId());
        savedDesignService.deleteSavedDesign(principal.getId(), id);
        log.info("Saved design {} deleted successfully for user: {}", id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    /**
     * Duplicates a saved design.
     */
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<ApiResponse<SavedDesign>> duplicate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        log.info("Duplicating saved design {} for user: {}", id, principal.getId());
        SavedDesign duplicated = savedDesignService.duplicateDesign(principal.getId(), id);
        log.info("Saved design {} duplicated successfully as {}", id, duplicated.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(duplicated));
    }
}
