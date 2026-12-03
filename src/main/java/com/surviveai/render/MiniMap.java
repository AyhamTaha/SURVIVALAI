package com.surviveai.render;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.visual.Camera;
import com.surviveai.visual.Obj;
import com.surviveai.visual.TerrainMap;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/** A small overview of the whole level with the view rectangle, the hero and the exit. */
public final class MiniMap {

    public static final int CELL = 4;

    private final WritableImage base;
    private final TerrainMap terrain;
    private final GameMap map;

    public MiniMap(GameMap map, TerrainMap terrain) {
        this.map = map;
        this.terrain = terrain;
        int w = terrain.width() * CELL, h = terrain.height() * CELL;
        int[] px = new int[w * h];
        for (int y = 0; y < terrain.height(); y++) {
            for (int x = 0; x < terrain.width(); x++) {
                int c = switch (terrain.ground(x, y)) {
                    case MEADOW -> 0xFF68AB48; case FOREST -> 0xFF2F6A3A; case HIGHLAND -> 0xFF8A9A6E; case SAND -> 0xFFE8D49A;
                    case WATER -> 0xFF2F7FA8; case DIRT -> 0xFFA37C4B; case SWAMP -> 0xFF4C6A44;
                };
                Obj o = terrain.object(x, y);
                int dot = switch (o) {
                    case OAK, PINE -> 0xFF1E4A2A; case ROCK, BOULDER -> 0xFF6B7079; case PALM -> 0xFF3F9B4B; case BOG -> 0xFF3B5A58;
                    case TENT, CRATE, FIRE -> 0xFFB3392E; default -> 0;
                };
                for (int dy = 0; dy < CELL; dy++) {
                    for (int dx = 0; dx < CELL; dx++) {
                        boolean inner = dx >= 1 && dx <= 2 && dy >= 1 && dy <= 2;
                        px[(y * CELL + dy) * w + x * CELL + dx] = dot != 0 && inner ? dot : c;
                    }
                }
            }
        }
        base = new WritableImage(w, h);
        base.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), px, 0, w);
    }

    public int width() {
        return terrain.width() * CELL;
    }

    public int height() {
        return terrain.height() * CELL;
    }

    /** @param enemy the monster's cell, or null */
    public void draw(GraphicsContext g, Camera cam, double heroWorldX, double heroWorldY, Set<Position> consumed,
                     Position enemy) {
        g.setImageSmoothing(false);
        g.drawImage(base, 0, 0);
        double k = CELL / 32.0;
        for (int y = 0; y < terrain.height(); y++) {
            for (int x = 0; x < terrain.width(); x++) {
                if (terrain.hasFood(x, y) && !consumed.contains(new Position(x, y))) {
                    g.setFill(Color.rgb(233, 56, 47));
                    g.fillRect(x * CELL + 1, y * CELL + 1, 2, 2);
                }
            }
        }
        g.setFill(Color.rgb(242, 193, 78));
        g.fillRect(map.exit().x() * CELL - 1, map.exit().y() * CELL - 1, 6, 6);
        if (enemy != null) {
            g.setFill(Color.WHITE);
            g.fillRect(enemy.x() * CELL - 2, enemy.y() * CELL - 2, 8, 8);
            g.setFill(Color.rgb(224, 40, 70));
            g.fillRect(enemy.x() * CELL - 1, enemy.y() * CELL - 1, 6, 6);
        }
        g.setFill(Color.rgb(46, 196, 182));
        g.fillRect(heroWorldX * k - 2, heroWorldY * k - 4, 5, 5);
        g.setStroke(Color.WHITE);
        g.setLineWidth(1);
        g.strokeRect(cam.x() * k + .5, cam.y() * k + .5, cam.viewWidth() * k, cam.viewHeight() * k);
    }

    /** Converts a click on the minimap to world pixels. */
    public static double[] toWorld(double mx, double my) {
        return new double[] {mx / CELL * 32.0, my / CELL * 32.0};
    }
}
