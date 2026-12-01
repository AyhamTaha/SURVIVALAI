package com.surviveai.render;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import com.surviveai.playback.PlaybackSnapshot;
import java.util.List;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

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
        draw(g, map, tile, player, null);
    }

    /**
     * Draws map, optional search overlay (explored, frontier, final path), player, and the
     * current-node ring on top. The overlay is read-only data from the playback layer.
     */
    public static void draw(GraphicsContext g, GameMap map, double tile, Position player,
                            PlaybackSnapshot<Position> overlay) {
        draw(g, map, tile, player, overlay, Set.of());
    }

    /** As above; food on {@code consumedFood} cells has been eaten and is drawn as plain floor. */
    public static void draw(GraphicsContext g, GameMap map, double tile, Position player,
                            PlaybackSnapshot<Position> overlay, Set<Position> consumedFood) {
        draw(g, map, tile, player, overlay, consumedFood, null, null);
    }

    /**
     * Full version. With {@code art} the tiles, exit and food are pixel-art sprites and {@code heroImage}
     * (already the right facing and walk frame) is the character; with null art the flat prototype look is used.
     */
    public static void draw(GraphicsContext g, GameMap map, double tile, Position player,
                            PlaybackSnapshot<Position> overlay, Set<Position> consumedFood,
                            Art art, Image heroImage) {
        g.setFill(ColorTheme.BACKGROUND);
        g.fillRect(0, 0, map.width() * tile, map.height() * tile);
        g.setImageSmoothing(art == null); // crisp pixels for sprites

        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                Position cell = new Position(x, y);
                TileType type = map.tileAt(cell);
                if (type == TileType.FOOD && consumedFood.contains(cell)) {
                    type = TileType.FLOOR;
                }
                if (art != null) {
                    g.drawImage(art.tile(type, x, y), x * tile, y * tile, tile, tile);
                } else {
                    drawTile(g, type, x * tile, y * tile, tile);
                }
            }
        }
        if (art != null) {
            g.drawImage(art.exit(), map.exit().x() * tile, map.exit().y() * tile, tile, tile);
            drawStartRing(g, map.start(), tile);
        } else {
            drawStartRing(g, map.start(), tile);
            drawMarker(g, map.exit(), tile, ColorTheme.EXIT, true);
        }
        if (overlay != null) {
            drawOverlay(g, overlay, tile);
        }
        if (player != null) {
            if (heroImage != null) {
                g.drawImage(heroImage, player.x() * tile, player.y() * tile, tile, tile);
            } else {
                drawPlayer(g, player, tile);
            }
        }
        if (overlay != null && overlay.current() != null) {
            drawCurrent(g, overlay.current(), tile);
        }
    }

    private static void drawOverlay(GraphicsContext g, PlaybackSnapshot<Position> o, double t) {
        for (Position p : o.explored()) {
            g.setFill(ColorTheme.EXPLORED);
            g.fillRect(p.x() * t, p.y() * t, t, t);
            g.setStroke(ColorTheme.EXPLORED_EDGE);
            g.setLineWidth(1);
            g.strokeRect(p.x() * t + 0.5, p.y() * t + 0.5, t - 1, t - 1);
        }
        double r = Math.max(3, t * 0.28);
        g.setFill(ColorTheme.FRONTIER);
        for (Position p : o.frontier()) {
            g.fillOval(p.x() * t + (t - r) / 2, p.y() * t + (t - r) / 2, r, r);
        }
        List<Position> path = o.path();
        if (path.size() > 1) {
            strokePath(g, path, t, ColorTheme.PATH_OUTLINE, Math.max(4, t * 0.32));
            strokePath(g, path, t, ColorTheme.PATH, Math.max(2, t * 0.16));
        }
    }

    private static void strokePath(GraphicsContext g, List<Position> path, double t, Color color, double width) {
        g.setStroke(color);
        g.setLineWidth(width);
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);
        for (int i = 1; i < path.size(); i++) {
            Position a = path.get(i - 1);
            Position b = path.get(i);
            g.strokeLine((a.x() + 0.5) * t, (a.y() + 0.5) * t, (b.x() + 0.5) * t, (b.y() + 0.5) * t);
        }
        g.setLineWidth(1);
    }

    private static void drawCurrent(GraphicsContext g, Position p, double t) {
        double inset = t * 0.08;
        g.setStroke(ColorTheme.CURRENT);
        g.setLineWidth(Math.max(2.5, t * 0.12));
        g.strokeOval(p.x() * t + inset, p.y() * t + inset, t - 2 * inset, t - 2 * inset);
        g.setLineWidth(1);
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
