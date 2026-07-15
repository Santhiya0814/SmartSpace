package com.smartspace.controller;

import com.smartspace.dto.request.LoginRequest;
import com.smartspace.dto.request.RegisterRequest;
import com.smartspace.dto.response.ApiResponse;
import com.smartspace.dto.response.AuthResponse;
import com.smartspace.service.AuthService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for authentication operations.
 *
 * <p>Handles user registration, user login, and admin login.
 * All endpoints are publicly accessible (no authentication required).</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * Constructs the AuthController with required dependencies.
     *
     * @param authService the authentication service
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new user account.
     *
     * <p>Creates a new user with the provided registration details and returns
     * a JWT token along with user information upon successful registration.</p>
     *
     * @param request the registration request containing user details
     * @return ResponseEntity with CREATED status and authentication response
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        log.info("Registration request received for email: {}", request.getEmail());
        AuthResponse response = authService.register(request);
        log.info("User registered successfully: {}", request.getEmail());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    /**
     * Authenticates an existing user.
     *
     * <p>Validates the user's credentials and returns a JWT token
     * along with user information upon successful authentication.</p>
     *
     * @param request the login request containing email and password
     * @return ResponseEntity with OK status and authentication response
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        log.info("Login request received for email: {}", request.getEmail());
        AuthResponse response = authService.login(request);
        log.info("User logged in successfully: {}", request.getEmail());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Authenticates an admin user.
     *
     * <p>Validates admin credentials and returns a JWT token along with
     * admin user information. Only users with ADMIN role can authenticate
     * through this endpoint.</p>
     *
     * @param request the login request containing admin email and password
     * @return ResponseEntity with OK status and authentication response
     */
    @PostMapping("/admin/login")
    public ResponseEntity<ApiResponse<AuthResponse>> adminLogin(
            @Valid @RequestBody LoginRequest request) {
        log.info("Admin login request received for email: {}", request.getEmail());
        AuthResponse response = authService.adminLogin(request);
        log.info("Admin logged in successfully: {}", request.getEmail());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
