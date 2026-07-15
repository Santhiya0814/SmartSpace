package com.smartspace.dto.request;

import com.smartspace.model.Room;
import lombok.Data;
import java.util.List;

/**
 * Request body for PUT /api/saved/{id}/layout.
 * Carries the full edited room list plus recalculated metrics.
 */
@Data
public class LayoutUpdateRequest {
    private List<Room> rooms;
    private int vastuScore;
    private int ventilationScore;
    private int spaceUtilization;
    private int naturalLightScore;
    private int privacyScore;
    private int accessibilityScore;
    private double constructionCostPerSqft;
}
