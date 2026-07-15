package com.smartspace.service;

import com.smartspace.dto.request.LoginRequest;
import com.smartspace.dto.request.RegisterRequest;
import com.smartspace.dto.response.AuthResponse;
import com.smartspace.exception.DuplicateResourceException;
import com.smartspace.exception.ResourceNotFoundException;
import com.smartspace.exception.UnauthorizedException;
import com.smartspace.model.Admin;
import com.smartspace.model.User;
import com.smartspace.repository.AdminRepository;
import com.smartspace.repository.UserRepository;
import com.smartspace.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service responsible for authentication and authorization operations.
 *
 * <p>Handles user registration, user login, and admin login flows.
 * Passwords are hashed using BCrypt and JWT tokens are issued upon
 * successful authentication.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Registers a new user account.
     *
     * <p>Validates that the email is not already in use, hashes the password,
     * persists the user document, and returns an {@link AuthResponse}
     * containing a JWT token and user details.</p>
     *
     * @param request the registration payload
     * @return an {@link AuthResponse} with token and user info
     * @throws DuplicateResourceException if the email is already registered
     */
    public AuthResponse register(RegisterRequest request) {
        log.info("Attempting to register user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed — email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        String token = jwtTokenProvider.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getRole());

        return AuthResponse.builder()
                .token(token)
                .userId(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    /**
     * Authenticates an existing user.
     *
     * <p>Looks up the user by email, verifies the password, and issues
     * a JWT token on success.</p>
     *
     * @param request the login payload containing email and password
     * @return an {@link AuthResponse} with token and user info
     * @throws ResourceNotFoundException if no user exists with the given email
     * @throws UnauthorizedException     if the password does not match
     */
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed — user not found: {}", request.getEmail());
                    return new ResourceNotFoundException("User", "email", request.getEmail());
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Login failed — invalid password for user: {}", request.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());
        log.info("User logged in successfully: {}", user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    /**
     * Authenticates an admin user.
     *
     * <p>Operates identically to {@link #loginUser(LoginRequest)} but queries
     * the {@link AdminRepository} and assigns the {@code ADMIN} role.</p>
     *
     * @param request the login payload containing email and password
     * @return an {@link AuthResponse} with token and admin info
     * @throws ResourceNotFoundException if no admin exists with the given email
     * @throws UnauthorizedException     if the password does not match
     */
    public AuthResponse adminLogin(LoginRequest request) {
        log.info("Admin login attempt for email: {}", request.getEmail());

        Admin admin = adminRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Admin login failed — admin not found: {}", request.getEmail());
                    return new ResourceNotFoundException("Admin", "email", request.getEmail());
                });

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            log.warn("Admin login failed — invalid password for admin: {}", request.getEmail());
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(admin.getId(), admin.getEmail(), "ADMIN");
        log.info("Admin logged in successfully: {}", admin.getEmail());

        return AuthResponse.builder()
                .token(token)
                .userId(admin.getId())
                .name(admin.getName())
                .email(admin.getEmail())
                .role("ADMIN")
                .build();
    }
}
