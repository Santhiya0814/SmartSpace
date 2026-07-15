package com.smartspace.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Custom {@link UserDetails} implementation used throughout the
 * SmartSpace AI security layer.
 *
 * <p>Wraps essential identity information (ID, email, hashed password,
 * role) and exposes it via the Spring Security contract. A static
 * factory method simplifies construction from domain objects.</p>
 *
 * @author SmartSpace AI Team
 * @since 1.0
 */
@Data
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private static final long serialVersionUID = 1L;

    /** Unique user / admin identifier (MongoDB {@code _id}). */
    private final String id;

    /** Email address – also used as the Spring Security username. */
    private final String email;

    /** BCrypt-hashed password. */
    private final String password;

    /** Role string, e.g. {@code USER} or {@code ADMIN}. */
    private final String role;

    /** Granted authorities derived from the role. */
    private final Collection<? extends GrantedAuthority> authorities;

    // ------------------------------------------------------------------ //
    //  Factory
    // ------------------------------------------------------------------ //

    /**
     * Creates a {@link UserPrincipal} from raw identity fields.
     *
     * <p>The role is automatically prefixed with {@code ROLE_} and
     * wrapped in a {@link SimpleGrantedAuthority} so that Spring
     * Security's {@code hasRole()} checks work correctly.</p>
     *
     * @param id       unique identifier
     * @param email    email address
     * @param password hashed password
     * @param role     role name without the {@code ROLE_} prefix
     * @return a fully constructed {@link UserPrincipal}
     */
    public static UserPrincipal create(String id, String email, String password, String role) {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())
        );
        return new UserPrincipal(id, email, password, role, authorities);
    }

    // ------------------------------------------------------------------ //
    //  UserDetails contract
    // ------------------------------------------------------------------ //

    /**
     * Returns the email as the Spring Security username.
     *
     * @return the user's email address
     */
    @Override
    public String getUsername() {
        return email;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
