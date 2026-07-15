package com.smartspace.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    private String name;
    private int x;
    private int y;
    private int width;
    private int height;
    private int area;          // real sqft
    private String color;
    private int doors;
    private int windows;

    // ── Advanced editor fields ────────────────────────────────────────────
    @Builder.Default private double rotation     = 0;
    @Builder.Default private double wallThickness = 6;   // inches
    @Builder.Default private String floorType    = "Tile";
    @Builder.Default private double ceilingHeight = 10.0; // feet
    @Builder.Default private boolean locked      = false;
    @Builder.Default private int zIndex          = 0;

    // ── Real-world dimensions (feet) ──────────────────────────────────────
    private double widthFt;
    private double heightFt;
}
