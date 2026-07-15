package com.smartspace.repository;

import com.smartspace.model.Admin;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for {@link Admin} document operations.
 *
 * <p>Manages CRUD operations and custom queries against the MongoDB
 * {@code admins} collection. Provides email-based lookup and existence
 * checks for administrator accounts.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@Repository
public interface AdminRepository extends MongoRepository<Admin, String> {

    /**
     * Finds an admin by their email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the admin if found, or empty otherwise
     */
    Optional<Admin> findByEmail(String email);

    /**
     * Checks whether an admin with the given email address already exists.
     *
     * @param email the email address to check
     * @return {@code true} if an admin with the email exists, {@code false} otherwise
     */
    boolean existsByEmail(String email);
}
