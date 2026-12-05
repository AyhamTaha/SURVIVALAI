package com.surviveai.render;

import javafx.scene.paint.Color;

/** Single source of truth for colors; values mirror docs/UI_UX_GUIDELINES.md. */
public final class ColorTheme {
    private ColorTheme() {}

    public static final Color BACKGROUND = Color.web("#23262e");
    public static final Color PANEL = Color.web("#2f333d");
    public static final Color WALL = Color.web("#3b3f4a");
    public static final Color WALL_EDGE = Color.web("#2a2d36");
    public static final Color FLOOR = Color.web("#6b8f5a");
    public static final Color FLOOR_GRID = Color.web("#5f8250");
    public static final Color FOOD = Color.web("#e94f37");
    public static final Color START = Color.web("#4fc3f7");
    public static final Color PLAYER = Color.web("#2ec4b6");
    public static final Color PLAYER_OUTLINE = Color.web("#0b3d3a");
    public static final Color EXIT = Color.web("#f2c14e");
    public static final Color TEXT = Color.web("#e8e8e8");

    // AI visualization overlay (see docs/UI_UX_GUIDELINES.md)
    public static final Color EXPLORED = Color.web("#f2c14e", 0.45);
    public static final Color EXPLORED_EDGE = Color.web("#f2c14e", 0.9);
    public static final Color FRONTIER = Color.web("#4fc3f7");
    public static final Color CURRENT = Color.web("#ff4fd8");
    public static final Color PATH = Color.web("#ffffff");
    public static final Color PATH_OUTLINE = Color.web("#1b1d23");

    /** The colour of each algorithm's search wave, in the order BFS, DFS, Greedy, A*, IDS; gold if unknown. */
    public static javafx.scene.paint.Color wave(int algorithm) {
        return switch (algorithm) {
            case 0 -> javafx.scene.paint.Color.rgb(64, 156, 255);
            case 1 -> javafx.scene.paint.Color.rgb(184, 108, 255);
            case 2 -> javafx.scene.paint.Color.rgb(255, 140, 36);
            case 3 -> javafx.scene.paint.Color.rgb(38, 240, 170);
            case 4 -> javafx.scene.paint.Color.rgb(250, 232, 58);
            default -> javafx.scene.paint.Color.rgb(255, 205, 90);
        };
    }
}
