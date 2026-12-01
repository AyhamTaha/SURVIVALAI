package com.surviveai.visual;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;

/**
 * The look of a level: ground type and object per cell. It is derived from, or generated together with, the
 * logic {@link GameMap} and never changes it. The game logic, search and rules do not know this class exists.
 */
public final class TerrainMap {

    private final int width;
    private final int height;
    private final Ground[] ground;
    private final Obj[] objects;
    private final boolean[] food;
    private final boolean[] trail;
    private final int exitDx;
    private final int exitDy;
    private final int seed;

    public TerrainMap(int width, int height, Ground[] ground, Obj[] objects, boolean[] food, boolean[] trail,
                      int exitDx, int exitDy, int seed) {
        this.width = width;
        this.height = height;
        this.ground = ground;
        this.objects = objects;
        this.food = food;
        this.trail = trail;
        this.exitDx = exitDx;
        this.exitDy = exitDy;
        this.seed = seed;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int seed() {
        return seed;
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public Ground ground(int x, int y) {
        return ground[y * width + x];
    }

    public Obj object(int x, int y) {
        return objects[y * width + x];
    }

    public boolean hasFood(int x, int y) {
        return food[y * width + x];
    }

    public boolean isTrail(int x, int y) {
        return trail[y * width + x];
    }

    /** Direction from the exit cell toward the water (a dock and boat are drawn there), or (0,0) for a flag exit. */
    public int exitDx() {
        return exitDx;
    }

    public int exitDy() {
        return exitDy;
    }

    public boolean hasDock() {
        return exitDx != 0 || exitDy != 0;
    }

    /**
     * Derives a look for any text-map level: dense wall regions become forest (pines and oaks, some rocks),
     * open regions meadow, narrow corridors a dirt trail. Deterministic for a given map and seed.
     */
    public static TerrainMap derive(GameMap map, int seed) {
        int w = map.width(), h = map.height();
        Ground[] g = new Ground[w * h];
        Obj[] o = new Obj[w * h];
        java.util.Arrays.fill(o, Obj.NONE);
        boolean[] f = new boolean[w * h];
        boolean[] tr = new boolean[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                Position p = new Position(x, y);
                int walls = 0;
                for (int dy = -2; dy <= 2; dy++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        Position q = new Position(x + dx, y + dy);
                        if (!map.inBounds(q) || !map.isWalkable(q)) {
                            walls++;
                        }
                    }
                }
                double r = Noise.hash(x, y, seed * 7 + 1), r2 = Noise.hash(x, y, seed * 7 + 2);
                boolean border = x == 0 || y == 0 || x == w - 1 || y == h - 1;
                if (!map.isWalkable(p)) {
                    g[i] = Ground.FOREST;
                    if (border || walls > 15) {
                        o[i] = r2 < .7 ? Obj.PINE : Obj.OAK;
                    } else {
                        o[i] = r < .22 ? Obj.ROCK : r < .3 ? Obj.BOULDER : r2 < .5 ? Obj.OAK : Obj.PINE;
                    }
                } else {
                    int open = map.neighbors(p).size();
                    g[i] = open <= 2 && walls > 11 ? Ground.DIRT : walls > 13 ? Ground.FOREST : Ground.MEADOW;
                    tr[i] = g[i] == Ground.DIRT;
                    f[i] = map.tileAt(p) == TileType.FOOD;
                }
            }
        }
        return new TerrainMap(w, h, g, o, f, tr, 0, 0, seed);
    }
}
