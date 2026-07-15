package com.smartspace.repository;

import com.smartspace.model.Recommendation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for {@link Recommendation} document operations.
 *
 * <p>Manages CRUD operations and custom queries against the MongoDB
 * {@code recommendations} collection. Supports retrieval of recommendation
 * history per user, ordered by creation date, and provides counting
 * capabilities for usage analytics.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@Repository
public interface RecommendationRepository extends MongoRepository<Recommendation, String> {

    /**
     * Finds all recommendations for a specific user, ordered by creation date descending.
     *
     * <p>Returns the most recent recommendations first, suitable for
     * displaying recommendation history in reverse chronological order.</p>
     *
     * @param userId the unique identifier of the user
     * @return a list of recommendations sorted by creation date (newest first)
     */
    List<Recommendation> findByUserIdOrderByCreatedAtDesc(String userId);

    /**
     * Finds all recommendations associated with a specific user.
     *
     * @param userId the unique identifier of the user
     * @return a list of all recommendations for the given user
     */
    List<Recommendation> findByUserId(String userId);

    /**
     * Counts the total number of recommendations generated for a specific user.
     *
     * @param userId the unique identifier of the user
     * @return the total count of recommendations for the given user
     */
    long countByUserId(String userId);
}
