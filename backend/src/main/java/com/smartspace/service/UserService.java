package com.smartspace.service;

import com.smartspace.dto.request.UpdateProfileRequest;
import com.smartspace.dto.response.UserProfileResponse;
import com.smartspace.exception.ResourceNotFoundException;
import com.smartspace.model.User;
import com.smartspace.model.Address;
import com.smartspace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsible for user profile operations.
 *
 * <p>Provides functionality to retrieve a single user profile,
 * update profile fields selectively (null-safe), and list all
 * users for admin dashboards.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Retrieves a user profile by user ID.
     *
     * @param userId the unique identifier of the user
     * @return the mapped {@link UserProfileResponse}
     * @throws ResourceNotFoundException if no user exists with the given ID
     */
    public UserProfileResponse getUserProfile(String userId) {
        log.info("Fetching profile for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User", "id", userId);
                });

        log.debug("Profile retrieved successfully for user: {}", user.getEmail());
        return mapToProfileResponse(user);
    }

    /**
     * Updates a user's profile with non-null fields from the request.
     *
     * <p>Only fields that are present (non-null) in the request will be
     * overwritten. All other fields remain unchanged, enabling true
     * partial-update semantics.</p>
     *
     * @param userId  the unique identifier of the user
     * @param request the update payload with optional fields
     * @return the updated {@link UserProfileResponse}
     * @throws ResourceNotFoundException if no user exists with the given ID
     */
    public UserProfileResponse updateUserProfile(String userId, UpdateProfileRequest request) {
        log.info("Updating profile for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User", "id", userId);
                });

        if (request.getName() != null) {
            log.debug("Updating name for user {}: {} -> {}", userId, user.getName(), request.getName());
            user.setName(request.getName());
        }
        if (request.getPhone() != null) {
            log.debug("Updating phone for user {}", userId);
            user.setPhone(request.getPhone());
        }
        
        // Update embedded address
        Address currentAddress = user.getAddress();
        if (currentAddress == null) {
            currentAddress = new Address();
        }
        boolean addressUpdated = false;
        if (request.getCity() != null) {
            currentAddress.setCity(request.getCity());
            addressUpdated = true;
        }
        if (request.getState() != null) {
            currentAddress.setState(request.getState());
            addressUpdated = true;
        }
        if (request.getPincode() != null) {
            currentAddress.setPincode(request.getPincode());
            addressUpdated = true;
        }
        if (addressUpdated) {
            user.setAddress(currentAddress);
        }

        if (request.getProfileImage() != null) {
            user.setProfileImage(request.getProfileImage());
        }
        if (request.getDarkMode() != null) {
            user.setDarkMode(request.getDarkMode());
        }

        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);
        log.info("Profile updated successfully for user ID: {}", userId);

        return mapToProfileResponse(updatedUser);
    }

    /**
     * Retrieves all user profiles.
     *
     * <p>Intended for administrative use. Returns every registered user
     * mapped to their profile response DTO.</p>
     *
     * @return a list of all {@link UserProfileResponse} objects
     */
    public List<UserProfileResponse> getAllUsers() {
        log.info("Fetching all user profiles");

        List<User> users = userRepository.findAll();
        log.info("Total users found: {}", users.size());

        return users.stream()
                .map(this::mapToProfileResponse)
                .collect(Collectors.toList());
    }

    // ──────────────────────────────────────────────
    //  Private helpers
    // ──────────────────────────────────────────────

    /**
     * Maps a {@link User} domain model to a {@link UserProfileResponse} DTO.
     *
     * @param user the user entity
     * @return the corresponding profile response
     */
    private UserProfileResponse mapToProfileResponse(User user) {
        Address addr = user.getAddress();
        return UserProfileResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .profileImage(user.getProfileImage())
                .city(addr != null ? addr.getCity() : null)
                .state(addr != null ? addr.getState() : null)
                .pincode(addr != null ? addr.getPincode() : null)
                .darkMode(user.isDarkMode())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
