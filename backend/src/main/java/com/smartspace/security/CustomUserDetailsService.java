package com.smartspace.security;

import com.smartspace.repository.AdminRepository;
import com.smartspace.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom {@link UserDetailsService} that resolves a Spring Security
 * {@link UserDetails} by email address.
 *
 * <p>The lookup strategy checks the <strong>users</strong> collection first;
 * if no match is found it falls back to the <strong>admins</strong>
 * collection. This allows both regular users and administrators to
 * authenticate through a single service.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;

    /**
     * Constructs the service with the required repositories.
     *
     * @param userRepository  Spring Data repository for the {@code users} collection
     * @param adminRepository Spring Data repository for the {@code admins} collection
     */
    public CustomUserDetailsService(UserRepository userRepository,
                                    AdminRepository adminRepository) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
    }

    // ------------------------------------------------------------------ //
    //  UserDetailsService contract
    // ------------------------------------------------------------------ //

    /**
     * Locates a user (or admin) by email address.
     *
     * <p>First queries the {@code users} collection. If the email is not
     * found there, the {@code admins} collection is queried. When a match
     * is found in either collection a {@link UserPrincipal} is returned;
     * otherwise a {@link UsernameNotFoundException} is thrown.</p>
     *
     * @param email the email address identifying the user
     * @return a fully populated {@link UserDetails} instance
     * @throws UsernameNotFoundException if no user or admin is found
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Attempting to load user by email: {}", email);

        // 1. Try the users collection
        var userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            var user = userOpt.get();
            log.debug("Found user in users collection: id={}", user.getId());
            return UserPrincipal.create(
                    user.getId(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getRole()
            );
        }

        // 2. Fall back to the admins collection
        var adminOpt = adminRepository.findByEmail(email);
        if (adminOpt.isPresent()) {
            var admin = adminOpt.get();
            log.debug("Found user in admins collection: id={}", admin.getId());
            return UserPrincipal.create(
                    admin.getId(),
                    admin.getEmail(),
                    admin.getPassword(),
                    admin.getRole()
            );
        }

        // 3. Not found anywhere
        log.warn("User not found with email: {}", email);
        throw new UsernameNotFoundException(
                "User not found with email: " + email
        );
    }

    // ------------------------------------------------------------------ //
    //  Additional lookup by ID (used by JwtAuthenticationFilter)
    // ------------------------------------------------------------------ //

    /**
     * Locates a user (or admin) by their unique MongoDB identifier.
     *
     * <p>This is useful when the JWT subject (user ID) must be resolved
     * to a full {@link UserDetails} during request filtering.</p>
     *
     * @param id the unique identifier
     * @return a fully populated {@link UserDetails} instance
     * @throws UsernameNotFoundException if no user or admin matches the ID
     */
    public UserDetails loadUserById(String id) throws UsernameNotFoundException {
        log.debug("Attempting to load user by id: {}", id);

        var userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            var user = userOpt.get();
            return UserPrincipal.create(
                    user.getId(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getRole()
            );
        }

        var adminOpt = adminRepository.findById(id);
        if (adminOpt.isPresent()) {
            var admin = adminOpt.get();
            return UserPrincipal.create(
                    admin.getId(),
                    admin.getEmail(),
                    admin.getPassword(),
                    admin.getRole()
            );
        }

        throw new UsernameNotFoundException("User not found with id: " + id);
    }
}
