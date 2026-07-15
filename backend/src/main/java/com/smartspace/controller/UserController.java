package com.smartspace.controller;

import com.smartspace.dto.request.UpdateProfileRequest;
import com.smartspace.dto.response.ApiResponse;
import com.smartspace.dto.response.UserProfileResponse;
import com.smartspace.repository.RecommendationRepository;
import com.smartspace.repository.SavedDesignRepository;
import com.smartspace.security.UserPrincipal;
import com.smartspace.service.UserService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for user profile management.
 *
 * <p>Provides endpoints for retrieving and updating the authenticated
 * user's profile information. All endpoints require authentication.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/user")
@Slf4j
public class UserController {

    private final UserService userService;
    private final RecommendationRepository recommendationRepository;
    private final SavedDesignRepository savedDesignRepository;

    public UserController(UserService userService,
                          RecommendationRepository recommendationRepository,
                          SavedDesignRepository savedDesignRepository) {
        this.userService = userService;
        this.recommendationRepository = recommendationRepository;
        this.savedDesignRepository = savedDesignRepository;
    }

    /**
     * Retrieves the authenticated user's profile.
     *
     * <p>Returns the complete profile information for the currently
     * authenticated user, including name, email, phone, and preferences.</p>
     *
     * @param principal the authenticated user's security principal
     * @return ResponseEntity with the user's profile information
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        log.info("Fetching profile for user: {}", principal.getId());
        UserProfileResponse profile = userService.getUserProfile(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * Updates the authenticated user's profile.
     *
     * <p>Allows the user to update their profile details such as name,
     * phone number, and preferences. Email cannot be changed through
     * this endpoint.</p>
     *
     * @param principal the authenticated user's security principal
     * @param request   the update profile request containing fields to update
     * @return ResponseEntity with the updated profile information
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        log.info("Updating profile for user: {}", principal.getId());
        UserProfileResponse updatedProfile = userService.updateUserProfile(principal.getId(), request);
        log.info("Profile updated successfully for user: {}", principal.getId());
        return ResponseEntity.ok(ApiResponse.success(updatedProfile));
    }

    /**
     * Returns aggregate stats for the user's dashboard.
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats(
            @AuthenticationPrincipal UserPrincipal principal) {
        String uid = principal.getId();
        long totalRecs  = recommendationRepository.countByUserId(uid);
        long savedCount = savedDesignRepository.countByUserId(uid);
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "totalRecommendations", totalRecs,
                "savedDesigns", savedCount
        )));
    }
}
