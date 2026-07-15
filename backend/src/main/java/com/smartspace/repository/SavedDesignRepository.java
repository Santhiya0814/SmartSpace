package com.smartspace.repository;

import com.smartspace.model.SavedDesign;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link SavedDesign} document operations.
 *
 * <p>Manages CRUD operations and custom queries against the MongoDB
 * {@code saved_designs} collection. Supports retrieval of a user's saved
 * designs ordered by save date, ownership-scoped lookups, counting, and
 * duplicate detection to prevent saving the same recommendation twice.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@Repository
public interface SavedDesignRepository extends MongoRepository<SavedDesign, String> {

    /**
     * Finds all saved designs for a specific user, ordered by save date descending.
     *
     * <p>Returns the most recently saved designs first, suitable for
     * displaying a user's design collection in reverse chronological order.</p>
     *
     * @param userId the unique identifier of the user
     * @return a list of saved designs sorted by save date (newest first)
     */
    List<SavedDesign> findByUserIdOrderBySavedAtDesc(String userId);

    /**
     * Finds a specific saved design owned by a particular user.
     *
     * <p>This method ensures ownership-scoped access so users can only
     * retrieve their own saved designs.</p>
     *
     * @param userId the unique identifier of the user
     * @param id     the unique identifier of the saved design
     * @return an {@link Optional} containing the saved design if found and owned by the user
     */
    Optional<SavedDesign> findByUserIdAndId(String userId, String id);

    /**
     * Counts the total number of designs saved by a specific user.
     *
     * @param userId the unique identifier of the user
     * @return the total count of saved designs for the given user
     */
    long countByUserId(String userId);

    /**
     * Checks whether a user has already saved a specific recommendation.
     *
     * <p>Prevents duplicate saves by verifying if a recommendation has
     * already been bookmarked by the user.</p>
     *
     * @param userId           the unique identifier of the user
     * @param recommendationId the unique identifier of the recommendation
     * @return {@code true} if the user has already saved this recommendation, {@code false} otherwise
     */
    boolean existsByUserIdAndRecommendationId(String userId, String recommendationId);
}
