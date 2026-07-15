package com.smartspace.engine;

import com.smartspace.model.Room;
import lombok.Builder;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Complete Vastu Shastra validation engine.
 *
 * Rules are derived from classical Vastu texts and adapted for modern
 * Indian residential layouts. Each facing direction has its own ideal
 * room placement map. The engine evaluates actual room positions on the
 * 800×700 canvas and returns per-room compliance + suggestions.
 */
@Component
public class VastuEngine {

    private static final int CW = 800;
    private static final int CH = 700;

    // Canvas quadrant boundaries
    private static final int MX = CW / 2;  // 400
    private static final int MY = CH / 2;  // 350

    // ── Result types ──────────────────────────────────────────────────────

    @Data @Builder
    public static class VastuResult {
        private int score;                          // 0-100
        private List<RoomCompliance> roomResults;
        private List<String> suggestions;
        private List<String> positives;
    }

    @Data @Builder
    public static class RoomCompliance {
        private String roomName;
        private boolean compliant;
        private String status;   // "✓ Correct" | "⚠ Wrong placement"
        private String suggestion;
    }

    // ── Ideal quadrant map per facing direction ───────────────────────────
    // Quadrant encoding: NW=0, NE=1, SW=2, SE=3, N=4, S=5, E=6, W=7, CENTER=8
    // For canvas: top=North, bottom=South, left=West, right=East
    // NW = top-left, NE = top-right, SW = bottom-left, SE = bottom-right

    private static final Map<String, Map<String, int[]>> VASTU_RULES = new HashMap<>();

    static {
        // Each entry: roomType → [idealQuadrant, ...] (multiple acceptable quadrants)
        // Quadrant indices: 0=NW, 1=NE, 2=SW, 3=SE

        // NORTH FACING
        Map<String, int[]> north = new LinkedHashMap<>();
        north.put("Living Room",    new int[]{1, 0});   // NE or NW (front)
        north.put("Kitchen",        new int[]{3});       // SE
        north.put("Master Bedroom", new int[]{2});       // SW
        north.put("Bedroom",        new int[]{2, 3});    // SW or SE
        north.put("Dining",         new int[]{1, 3});    // NE or SE
        north.put("Bathroom",       new int[]{3, 2});    // SE or SW
        north.put("Master Bath",    new int[]{3});       // SE
        north.put("Pooja Room",     new int[]{1});       // NE
        north.put("Parking",        new int[]{0});       // NW
        north.put("Garden",         new int[]{1, 3});    // NE or SE
        north.put("Balcony",        new int[]{1, 0});    // NE or NW
        north.put("Utility",        new int[]{2});       // SW
        north.put("Staircase",      new int[]{2, 3});    // SW or SE
        VASTU_RULES.put("NORTH", north);

        // SOUTH FACING
        Map<String, int[]> south = new LinkedHashMap<>();
        south.put("Living Room",    new int[]{2, 3});   // SW or SE (front = south)
        south.put("Kitchen",        new int[]{3});       // SE
        south.put("Master Bedroom", new int[]{2});       // SW
        south.put("Bedroom",        new int[]{2, 0});    // SW or NW
        south.put("Dining",         new int[]{3, 2});    // SE or SW
        south.put("Bathroom",       new int[]{0, 1});    // NW or NE
        south.put("Master Bath",    new int[]{0});       // NW
        south.put("Pooja Room",     new int[]{1});       // NE
        south.put("Parking",        new int[]{0});       // NW
        south.put("Garden",         new int[]{1});       // NE (East)
        south.put("Balcony",        new int[]{2, 3});    // SW or SE
        south.put("Utility",        new int[]{0});       // NW
        south.put("Staircase",      new int[]{0, 2});    // NW or SW
        VASTU_RULES.put("SOUTH", south);

        // EAST FACING
        Map<String, int[]> east = new LinkedHashMap<>();
        east.put("Living Room",    new int[]{1, 3});    // NE or SE (front = east)
        east.put("Kitchen",        new int[]{3});        // SE
        east.put("Master Bedroom", new int[]{2});        // SW
        east.put("Bedroom",        new int[]{0, 2});     // NW or SW
        east.put("Dining",         new int[]{1, 3});     // NE or SE
        east.put("Bathroom",       new int[]{0});        // NW
        east.put("Master Bath",    new int[]{0});        // NW
        east.put("Pooja Room",     new int[]{1});        // NE
        east.put("Parking",        new int[]{1});        // NE
        east.put("Garden",         new int[]{1, 3});     // NE or SE
        east.put("Balcony",        new int[]{1, 3});     // NE or SE
        east.put("Utility",        new int[]{2});        // SW
        east.put("Staircase",      new int[]{2});        // SW
        VASTU_RULES.put("EAST", east);

        // WEST FACING
        Map<String, int[]> west = new LinkedHashMap<>();
        west.put("Living Room",    new int[]{0, 2});    // NW or SW (front = west)
        west.put("Kitchen",        new int[]{3});        // SE
        west.put("Master Bedroom", new int[]{2});        // SW
        west.put("Bedroom",        new int[]{1, 0});     // NE or NW
        west.put("Dining",         new int[]{0, 2});     // NW or SW
        west.put("Bathroom",       new int[]{1});        // NE
        west.put("Master Bath",    new int[]{1});        // NE
        west.put("Pooja Room",     new int[]{1});        // NE
        west.put("Parking",        new int[]{0});        // NW
        west.put("Garden",         new int[]{1});        // NE
        west.put("Balcony",        new int[]{0, 2});     // NW or SW
        west.put("Utility",        new int[]{2});        // SW
        west.put("Staircase",      new int[]{2, 3});     // SW or SE
        VASTU_RULES.put("WEST", west);

        // NORTHEAST FACING (same as NORTH with NE emphasis)
        VASTU_RULES.put("NORTHEAST", north);
        VASTU_RULES.put("NORTHWEST", north);
        VASTU_RULES.put("SOUTHEAST", south);
        VASTU_RULES.put("SOUTHWEST", south);
    }

    private static final Map<String, String> IDEAL_LOCATION_NAMES = Map.of(
        "Kitchen",        "South-East corner",
        "Master Bedroom", "South-West corner",
        "Pooja Room",     "North-East corner",
        "Parking",        "North-West corner",
        "Garden",         "North or East side",
        "Bathroom",       "South-East or North-West",
        "Living Room",    "North or East (near entrance)",
        "Staircase",      "South or West side"
    );

    // ─────────────────────────────────────────────────────────────────────
    public VastuResult evaluate(List<Room> rooms, String facingDirection) {
        String dir = (facingDirection != null ? facingDirection : "NORTH").toUpperCase();
        Map<String, int[]> rules = VASTU_RULES.getOrDefault(dir, VASTU_RULES.get("NORTH"));

        List<RoomCompliance> results  = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        List<String> positives   = new ArrayList<>();
        int totalPoints = 0, earnedPoints = 0;

        for (Room room : rooms) {
            String roomType = getRoomType(room.getName());
            int[] idealQuadrants = rules.get(roomType);
            if (idealQuadrants == null) continue;

            totalPoints++;
            int actualQuadrant = getQuadrant(room);
            boolean compliant = false;
            for (int q : idealQuadrants) {
                if (q == actualQuadrant) { compliant = true; break; }
            }

            if (compliant) {
                earnedPoints++;
                positives.add(room.getName() + " is correctly placed (" + quadrantName(actualQuadrant) + ")");
                results.add(RoomCompliance.builder()
                        .roomName(room.getName())
                        .compliant(true)
                        .status("✓ Correct placement")
                        .suggestion("")
                        .build());
            } else {
                String idealName = IDEAL_LOCATION_NAMES.getOrDefault(roomType,
                        "quadrant " + quadrantName(idealQuadrants[0]));
                String suggestion = "Move " + room.getName() + " to " + idealName;
                suggestions.add(suggestion);
                results.add(RoomCompliance.builder()
                        .roomName(room.getName())
                        .compliant(false)
                        .status("⚠ Wrong placement")
                        .suggestion(suggestion)
                        .build());
            }
        }

        int score = totalPoints == 0 ? 70 :
                (int) Math.round(50 + (earnedPoints / (double) totalPoints) * 50);

        return VastuResult.builder()
                .score(Math.min(100, score))
                .roomResults(results)
                .suggestions(suggestions)
                .positives(positives)
                .build();
    }

    // ─────────────────────────────────────────────────────────────────────
    private int getQuadrant(Room room) {
        int cx = room.getX() + room.getWidth()  / 2;
        int cy = room.getY() + room.getHeight() / 2;
        if (cx < MX && cy < MY) return 0; // NW
        if (cx >= MX && cy < MY) return 1; // NE
        if (cx < MX && cy >= MY) return 2; // SW
        return 3;                           // SE
    }

    private String quadrantName(int q) {
        return switch (q) {
            case 0 -> "North-West"; case 1 -> "North-East";
            case 2 -> "South-West"; default -> "South-East";
        };
    }

    private String getRoomType(String name) {
        if (name == null) return "";
        if (name.startsWith("Bedroom"))      return "Bedroom";
        if (name.startsWith("Bathroom"))     return "Bathroom";
        return name; // exact match for Master Bedroom, Kitchen, etc.
    }
}
