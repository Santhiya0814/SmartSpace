package com.smartspace.controller;

import com.smartspace.dto.request.FloorPlanTemplateRequest;
import com.smartspace.dto.response.AdminDashboardResponse;
import com.smartspace.dto.response.ApiResponse;
import com.smartspace.dto.response.FloorPlanTemplateResponse;
import com.smartspace.dto.response.UserProfileResponse;
import com.smartspace.service.AdminService;
import com.smartspace.service.UserService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
 * REST controller for admin operations.
 *
 * <p>Provides endpoints for admin dashboard statistics, user management,
 * and full CRUD operations on floor plan templates. All endpoints require
 * ADMIN role authorization.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin")
@Slf4j
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;

    /**
     * Constructs the AdminController with required dependencies.
     *
     * @param adminService the admin service
     * @param userService  the user service
     */
    public AdminController(AdminService adminService, UserService userService) {
        this.adminService = adminService;
        this.userService = userService;
    }

    /**
     * Retrieves the admin dashboard statistics.
     *
     * <p>Returns aggregated statistics including total users, total
     * recommendations generated, total saved designs, and template counts.</p>
     *
     * @return ResponseEntity with dashboard statistics
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard() {
        log.info("Fetching admin dashboard data");
        AdminDashboardResponse dashboard = adminService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }

    /**
     * Retrieves all registered users.
     *
     * <p>Returns a list of all user profiles in the system.
     * Intended for admin user management purposes.</p>
     *
     * @return ResponseEntity with a list of user profiles
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserProfileResponse>>> getUsers() {
        log.info("Fetching all users for admin");
        List<UserProfileResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Retrieves all floor plan templates.
     *
     * <p>Returns the complete list of available floor plan templates
     * that are used for generating recommendations.</p>
     *
     * @return ResponseEntity with a list of floor plan templates
     */
    @GetMapping("/templates")
    public ResponseEntity<ApiResponse<List<FloorPlanTemplateResponse>>> getTemplates() {
        log.info("Fetching all floor plan templates");
        List<FloorPlanTemplateResponse> templates = adminService.getAllTemplates();
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    /**
     * Creates a new floor plan template.
     *
     * <p>Adds a new floor plan template to the system that will be available
     * for the recommendation engine to match against user requirements.</p>
     *
     * @param request the template creation request with all template details
     * @return ResponseEntity with CREATED status and the created template
     */
    @PostMapping("/templates")
    public ResponseEntity<ApiResponse<FloorPlanTemplateResponse>> createTemplate(
            @Valid @RequestBody FloorPlanTemplateRequest request) {
        log.info("Creating new floor plan template: {}", request.getTemplateName());
        FloorPlanTemplateResponse template = adminService.createTemplate(request);
        log.info("Floor plan template created successfully: {}", template.getTemplateName());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(template));
    }

    /**
     * Updates an existing floor plan template.
     *
     * <p>Modifies the specified floor plan template with the provided
     * updated details.</p>
     *
     * @param id      the template ID to update
     * @param request the template update request with modified details
     * @return ResponseEntity with the updated template
     */
    @PutMapping("/templates/{id}")
    public ResponseEntity<ApiResponse<FloorPlanTemplateResponse>> updateTemplate(
            @PathVariable String id,
            @Valid @RequestBody FloorPlanTemplateRequest request) {
        log.info("Updating floor plan template: {}", id);
        FloorPlanTemplateResponse template = adminService.updateTemplate(id, request);
        log.info("Floor plan template updated successfully: {}", id);
        return ResponseEntity.ok(ApiResponse.success(template));
    }

    /**
     * Deletes a floor plan template.
     *
     * <p>Permanently removes the specified floor plan template from the system.
     * This action cannot be undone.</p>
     *
     * @param id the template ID to delete
     * @return ResponseEntity with OK status and no content body
     */
    @DeleteMapping("/templates/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(@PathVariable String id) {
        log.info("Deleting floor plan template: {}", id);
        adminService.deleteTemplate(id);
        log.info("Floor plan template deleted successfully: {}", id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
