package com.smartspace.repository;

import com.smartspace.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for {@link User} document operations.
 *
 * <p>Manages CRUD operations and custom queries against the MongoDB
 * {@code users} collection. Extends {@link MongoRepository} to inherit
 * standard persistence methods and adds domain-specific query methods
 * for email-based lookups and role-based counting.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Finds a user by their email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the user if found, or empty otherwise
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether a user with the given email address already exists.
     *
     * @param email the email address to check
     * @return {@code true} if a user with the email exists, {@code false} otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Counts the number of users assigned a specific role.
     *
     * @param role the role to count (e.g., "USER", "ADMIN")
     * @return the total number of users with the specified role
     */
    long countByRole(String role);
}
