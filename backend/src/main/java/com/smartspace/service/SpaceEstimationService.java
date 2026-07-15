package com.smartspace.service;

import com.smartspace.engine.VastuEngine;
import com.smartspace.model.HouseRequirement;
import com.smartspace.model.Room;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpaceEstimationService {

    private final VastuEngine vastuEngine;

    @Data @Builder
    public static class SpaceMetrics {
        private int vastuScore;
        private int ventilationScore;
        private int spaceUtilization;
        private int naturalLightScore;
        private int privacyScore;
        private int accessibilityScore;
        private int constructionCostPerSqft; // ₹ per sqft estimate
        private VastuEngine.VastuResult vastuDetail;
    }

    public SpaceMetrics compute(List<Room> rooms, HouseRequirement req) {
        VastuEngine.VastuResult vastuResult = vastuEngine.evaluate(rooms, req.getFacingDirection());

        return SpaceMetrics.builder()
                .vastuScore(vastuResult.getScore())
                .vastuDetail(vastuResult)
                .ventilationScore(computeVentilation(rooms, req))
                .spaceUtilization(computeUtilization(rooms, req))
                .naturalLightScore(computeNaturalLight(rooms, req))
                .privacyScore(computePrivacy(rooms))
                .accessibilityScore(computeAccessibility(rooms, req))
                .constructionCostPerSqft(estimateCostPerSqft(req))
                .build();
    }

    private int computeVentilation(List<Room> rooms, HouseRequirement req) {
        int totalWindows = rooms.stream().mapToInt(Room::getWindows).sum();
        int score = Math.min(55, 15 + totalWindows * 4);
        if (req.isHasBalcony()) score = Math.min(100, score + 15);
        if (req.isHasGarden())  score = Math.min(100, score + 8);
        long bedsOnPerimeter = rooms.stream()
                .filter(r -> r.getName().contains("Bedroom"))
                .filter(r -> r.getY() > 300).count();
        score = Math.min(100, score + (int) bedsOnPerimeter * 5);
        boolean hasCorridor = rooms.stream().anyMatch(r -> "Corridor".equals(r.getName()));
        if (hasCorridor) score = Math.min(100, score + 5);
        return score;
    }

    private int computeUtilization(List<Room> rooms, HouseRequirement req) {
        double totalSqft = rooms.stream()
                .filter(r -> !"Corridor".equals(r.getName()) && !"Garden".equals(r.getName()))
                .mapToInt(Room::getArea).sum();
        double plotArea = req.getPlotArea();
        if (plotArea <= 0) return 65;
        int pct = (int) Math.round((totalSqft / plotArea) * 100);
        return Math.min(92, Math.max(45, pct));
    }

    private int computeNaturalLight(List<Room> rooms, HouseRequirement req) {
        String dir = req.getFacingDirection() != null ? req.getFacingDirection().toUpperCase() : "NORTH";
        int base = switch (dir) {
            case "EAST"  -> 85;
            case "NORTH" -> 75;
            case "SOUTH" -> 65;
            default      -> 60;
        };
        int totalWindows = rooms.stream().mapToInt(Room::getWindows).sum();
        return Math.min(100, base + totalWindows * 2);
    }

    private int computePrivacy(List<Room> rooms) {
        // Bedrooms in rear zone (high y) = more private
        long privateRooms = rooms.stream()
                .filter(r -> r.getName().contains("Bedroom") || r.getName().contains("Bath"))
                .filter(r -> r.getY() > 280).count();
        long totalBedBath = rooms.stream()
                .filter(r -> r.getName().contains("Bedroom") || r.getName().contains("Bath"))
                .count();
        if (totalBedBath == 0) return 70;
        return Math.min(100, 50 + (int) (privateRooms * 50 / totalBedBath));
    }

    private int computeAccessibility(List<Room> rooms, HouseRequirement req) {
        int score = 60;
        boolean hasCorridor = rooms.stream().anyMatch(r -> "Corridor".equals(r.getName()));
        if (hasCorridor) score += 15;
        if (req.getFloors() == 1) score += 15; // single floor = fully accessible
        boolean hasParking = rooms.stream().anyMatch(r -> "Parking".equals(r.getName()));
        if (hasParking) score += 10;
        return Math.min(100, score);
    }

    private int estimateCostPerSqft(HouseRequirement req) {
        double budget = req.getBudget();
        // Rough ₹/sqft based on budget tier
        if (budget < 30)  return 1200;
        if (budget < 60)  return 1600;
        if (budget < 100) return 2200;
        return 3000;
    }
}
