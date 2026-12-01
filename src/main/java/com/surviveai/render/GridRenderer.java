package com.surviveai.render;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Draws a {@link GameMap} on a Canvas. Rendering only: it reads the model and never changes it.
 * Overlays (explored, frontier, path) are added in Milestone 6 as separate draw calls.
 */
public final class GridRenderer {

    private GridRenderer() {}

    /** Largest whole-pixel tile size that lets the whole map fit in the given area. */
    public static double tileSizeFor(GameMap map, double areaWidth, double areaHeight) {
        return Math.max(4, Math.floor(Math.min(areaWidth / map.width(), areaHeight / map.height())));
    }

    /** Draws the map and, if non-null, the player at the given cell. */
    public static void draw(GraphicsContext g, GameMap map, double tile, Position player) {
        g.setFill(ColorTheme.BACKGROUND);
        g.fillRect(0, 0, map.width() * tile, map.height() * tile);

        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                drawTile(g, map.tileAt(new Position(x, y)), x * tile, y * tile, tile);
            }
        }
        drawStartRing(g, map.start(), tile);
        drawMarker(g, map.exit(), tile, ColorTheme.EXIT, true);
        if (player != null) {
            drawPlayer(g, player, tile);
        }
    }

    private static void drawStartRing(GraphicsContext g, Position p, double t) {
        double inset = t * 0.15;
        g.setStroke(ColorTheme.START);
        g.setLineWidth(Math.max(2, t * 0.08));
        g.strokeOval(p.x() * t + inset, p.y() * t + inset, t - 2 * inset, t - 2 * inset);
        g.setLineWidth(1);
    }

    private static void drawPlayer(GraphicsContext g, Position p, double t) {
        double inset = t * 0.2;
        double size = t - 2 * inset;
        g.setFill(ColorTheme.PLAYER);
        g.fillOval(p.x() * t + inset, p.y() * t + inset, size, size);
        g.setStroke(ColorTheme.PLAYER_OUTLINE);
        g.setLineWidth(Math.max(1.5, t * 0.05));
        g.strokeOval(p.x() * t + inset, p.y() * t + inset, size, size);
        g.setLineWidth(1);
    }

    private static void drawTile(GraphicsContext g, TileType type, double px, double py, double t) {
        if (type == TileType.WALL) {
            g.setFill(ColorTheme.WALL);
            g.fillRect(px, py, t, t);
            g.setStroke(ColorTheme.WALL_EDGE);
            g.strokeRect(px + 0.5, py + 0.5, t - 1, t - 1);
            return;
        }
        g.setFill(ColorTheme.FLOOR);
        g.fillRect(px, py, t, t);
        g.setStroke(ColorTheme.FLOOR_GRID);
        g.strokeRect(px + 0.5, py + 0.5, t - 1, t - 1);
        if (type == TileType.FOOD) {
            g.setFill(ColorTheme.FOOD);
            double r = t * 0.5;
            g.fillOval(px + (t - r) / 2, py + (t - r) / 2, r, r);
        }
    }

    private static void drawMarker(GraphicsContext g, Position p, double t, Color color, boolean square) {
        double inset = t * 0.2;
        double size = t - 2 * inset;
        g.setFill(color);
        if (square) {
            g.fillRect(p.x() * t + inset, p.y() * t + inset, size, size);
        } else {
            g.fillOval(p.x() * t + inset, p.y() * t + inset, size, size);
        }
    }
}
