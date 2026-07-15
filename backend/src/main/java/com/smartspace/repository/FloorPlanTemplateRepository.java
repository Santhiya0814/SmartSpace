package com.smartspace.repository;

import com.smartspace.model.FloorPlanTemplate;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for {@link FloorPlanTemplate} document operations.
 *
 * <p>Manages CRUD operations and custom queries against the MongoDB
 * {@code floor_plan_templates} collection. Provides filtering capabilities
 * by architectural style, area range, room configuration, and tags to
 * support the recommendation engine's template matching logic.</p>
 *
 * @author SmartSpace Team
 * @version 1.0.0
 */
@Repository
public interface FloorPlanTemplateRepository extends MongoRepository<FloorPlanTemplate, String> {

    /**
     * Finds all floor plan templates matching the specified architectural style.
     *
     * @param style the architectural style to filter by (e.g., "modern", "traditional")
     * @return a list of templates matching the given style
     */
    List<FloorPlanTemplate> findByStyle(String style);

    /**
     * Finds all floor plan templates whose area range encompasses the specified area.
     *
     * <p>This query matches templates where {@code minArea <= area} and
     * {@code maxArea >= area2}, effectively finding templates suitable for
     * a given plot area.</p>
     *
     * @param area  the value to compare against the template's minimum area (minArea <= area)
     * @param area2 the value to compare against the template's maximum area (maxArea >= area2)
     * @return a list of templates whose area range includes the specified values
     */
    List<FloorPlanTemplate> findByMinPlotAreaLessThanEqualAndMaxPlotAreaGreaterThanEqual(double area, double area2);

    /**
     * Finds all floor plan templates with the exact number of bedrooms and bathrooms.
     *
     * @param bedrooms  the required number of bedrooms
     * @param bathrooms the required number of bathrooms
     * @return a list of templates matching the specified room configuration
     */
    List<FloorPlanTemplate> findByBedroomsAndBathrooms(int bedrooms, int bathrooms);

    /**
     * Finds all floor plan templates containing the specified tag.
     *
     * @param tag the tag to search for within the template's tag collection
     * @return a list of templates that include the specified tag
     */
    List<FloorPlanTemplate> findByTagsContaining(String tag);
}
