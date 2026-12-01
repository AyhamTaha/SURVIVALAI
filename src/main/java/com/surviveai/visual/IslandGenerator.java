package com.surviveai.visual;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Generates an island level: forest, meadow, highlands, swamp, beach and a lagoon, a winding dirt trail from the
 * camp to a dock, and berry bushes. Deterministic for a seed. It returns BOTH the logic map (what can be walked on)
 * and its look, and only returns maps in which the exit can be reached from the start.
 */
public final class IslandGenerator {

    public static final int WIDTH = 30;
    public static final int HEIGHT = 18;

    /** A generated level: logic map, look, and the seed that produced a solvable result. */
    public record Island(GameMap map, TerrainMap terrain, int seed) {}

    private IslandGenerator() {}

    public static Island generate(int seed) {
        for (int s = seed; s < seed + 400; s++) {
            Island island = tryGenerate(s);
            if (island != null) {
                return island;
            }
        }
        throw new IllegalStateException("No solvable island found near seed " + seed);
    }

    private static int idx(int x, int y) {
        return y * WIDTH + x;
    }

    private static boolean inb(int x, int y) {
        return x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT;
    }

    private static Island tryGenerate(int seed) {
        int n = WIDTH * HEIGHT;
        Ground[] ground = new Ground[n];
        Obj[] obj = new Obj[n];
        boolean[] food = new boolean[n];
        boolean[] trail = new boolean[n];
        java.util.Arrays.fill(obj, Obj.NONE);

        for (int ty = 0; ty < HEIGHT; ty++) {
            for (int tx = 0; tx < WIDTH; tx++) {
                double nz = Noise.value(tx * 8, ty * 8, 40, seed) - .5;
                double lag = Math.pow((tx - 29) / 10.5, 2) + Math.pow((ty - 17) / 8.2, 2) + nz * .55;
                double pond = Math.pow((tx - 6.5) / 2.6, 2) + Math.pow((ty - 13.5) / 2.1, 2) + nz * .5;
                Ground gt;
                if (lag < 1 || pond < 1) {
                    gt = Ground.WATER;
                } else if (lag < 1.5) {
                    gt = Ground.SAND;
                } else {
                    double f = (7 - ty) / 7.0 + nz * .9 + (tx < 5 ? .25 : 0);
                    double hi = Math.pow((tx - 15) / 6.5, 2) + Math.pow((ty - 15.8) / 3, 2) + nz * .6;
                    gt = f > .12 ? Ground.FOREST : pond < 2.9 ? Ground.SWAMP : hi < 1 ? Ground.HIGHLAND : Ground.MEADOW;
                }
                ground[idx(tx, ty)] = gt;
            }
        }
        int[] start = {2, 9};
        ground[idx(2, 9)] = Ground.MEADOW;

        // exit: a beach cell next to the water, nearest to (21, 11)
        double best = 1e9;
        int[] exit = {21, 11};
        int[] wdir = {1, 0};
        for (int ty = 0; ty < HEIGHT; ty++) {
            for (int tx = 0; tx < WIDTH; tx++) {
                if (ground[idx(tx, ty)] != Ground.SAND) {
                    continue;
                }
                for (int[] d : new int[][] {{1, 0}, {0, 1}, {0, -1}, {-1, 0}}) {
                    if (inb(tx + d[0], ty + d[1]) && ground[idx(tx + d[0], ty + d[1])] == Ground.WATER) {
                        double dist = Math.hypot(tx - 21, ty - 11);
                        if (dist < best) {
                            best = dist;
                            exit = new int[] {tx, ty};
                            wdir = d;
                        }
                    }
                }
            }
        }

        // a natural trail: a wobbling line through waypoints
        int[][] wp = {start, {7, 8}, {11, 10}, {15, 8}, {18, 11}, exit};
        for (int s = 0; s < wp.length - 1; s++) {
            int ax = wp[s][0], ay = wp[s][1], bx = wp[s + 1][0], by = wp[s + 1][1];
            int steps = Math.max(Math.abs(bx - ax), Math.abs(by - ay)) * 3;
            for (int k = 0; k <= steps; k++) {
                double t = steps == 0 ? 0 : k / (double) steps;
                double wob = Math.sin(t * 6.3 + s * 2 + seed) * .9;
                int x = (int) Math.round(ax + (bx - ax) * t);
                int y = (int) Math.round(ay + (by - ay) * t + (Math.abs(bx - ax) > Math.abs(by - ay) ? wob : 0));
                if (inb(x, y) && ground[idx(x, y)] != Ground.WATER) {
                    trail[idx(x, y)] = true;
                    if (Noise.hash(x, y, seed * 17 + 9) < .45 && inb(x, y + 1) && ground[idx(x, y + 1)] != Ground.WATER) {
                        trail[idx(x, y + 1)] = true;
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) {
            if (trail[i] && ground[i] != Ground.SAND) {
                ground[i] = Ground.DIRT;
            }
        }

        // obstacles by biome
        for (int ty = 0; ty < HEIGHT; ty++) {
            for (int tx = 0; tx < WIDTH; tx++) {
                int i = idx(tx, ty);
                Ground gt = ground[i];
                double r = Noise.hash(tx, ty, seed * 17 + 1), r2 = Noise.hash(tx, ty, seed * 17 + 2);
                if (trail[i]) {
                    continue;
                }
                switch (gt) {
                    case FOREST -> { if (r < .64) obj[i] = r2 < .68 ? Obj.PINE : Obj.OAK; }
                    case MEADOW -> { if (r < .05) obj[i] = Obj.OAK; else if (r < .085) obj[i] = Obj.BUSH; else if (r < .1) obj[i] = Obj.ROCK; }
                    case HIGHLAND -> { if (r < .3) obj[i] = Obj.ROCK; else if (r < .38) obj[i] = Obj.BOULDER; }
                    case SAND -> { if (r < .06) obj[i] = Obj.PALM; else if (r < .09) obj[i] = Obj.ROCK; }
                    case SWAMP -> { if (r < .24) obj[i] = Obj.BOG; else if (r < .31) obj[i] = Obj.STUMP; }
                    default -> { }
                }
            }
        }
        // keep the camp and the dock free, then place the camp props
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                int x = start[0] + dx, y = start[1] + dy;
                if (inb(x, y) && ground[idx(x, y)] != Ground.WATER) {
                    obj[idx(x, y)] = Obj.NONE;
                }
            }
        }
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (inb(exit[0] + dx, exit[1] + dy)) {
                    obj[idx(exit[0] + dx, exit[1] + dy)] = Obj.NONE;
                }
            }
        }
        obj[idx(1, 8)] = Obj.TENT;
        obj[idx(3, 8)] = Obj.FIRE;
        obj[idx(1, 10)] = Obj.CRATE;

        // berry bushes: free cells away from the trail, spaced apart, in a hashed (deterministic) order
        List<int[]> cand = new ArrayList<>();
        List<Double> key = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int x = i % WIDTH, y = i / WIDTH;
            if (ground[i] != Ground.WATER && obj[i] == Obj.NONE && !trail[i]
                    && Math.hypot(x - start[0], y - start[1]) > 4 && Math.hypot(x - exit[0], y - exit[1]) > 2) {
                cand.add(new int[] {i, x, y});
                key.add(Noise.hash(x, y, seed + 40));
            }
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < cand.size(); i++) {
            order.add(i);
        }
        order.sort(Comparator.comparingDouble(key::get));
        List<int[]> picked = new ArrayList<>();
        for (int ci : order) {
            int[] c = cand.get(ci);
            if (picked.size() >= 7) {
                break;
            }
            boolean spaced = true;
            for (int[] p : picked) {
                if (Math.hypot(p[1] - c[1], p[2] - c[2]) <= 4) {
                    spaced = false;
                    break;
                }
            }
            if (spaced) {
                picked.add(c);
                food[c[0]] = true;
            }
        }

        // logic map: obstacles and water are walls, bushes are food
        TileType[][] tiles = new TileType[HEIGHT][WIDTH];
        boolean[] walk = new boolean[n];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int i = idx(x, y);
                walk[i] = ground[i] != Ground.WATER && obj[i] == Obj.NONE;
                tiles[y][x] = !walk[i] ? TileType.WALL : food[i] ? TileType.FOOD : TileType.FLOOR;
            }
        }
        if (!reachable(walk, start, exit)) {
            return null;
        }
        GameMap map = new GameMap(tiles, new Position(start[0], start[1]), new Position(exit[0], exit[1]));
        TerrainMap terrain = new TerrainMap(WIDTH, HEIGHT, ground, obj, food, trail, wdir[0], wdir[1], seed);
        return new Island(map, terrain, seed);
    }

    private static boolean reachable(boolean[] walk, int[] start, int[] exit) {
        boolean[] seen = new boolean[walk.length];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(idx(start[0], start[1]));
        seen[idx(start[0], start[1])] = true;
        while (!q.isEmpty()) {
            int i = q.poll(), x = i % WIDTH, y = i / WIDTH;
            for (int[] d : new int[][] {{0, -1}, {1, 0}, {0, 1}, {-1, 0}}) {
                int nx = x + d[0], ny = y + d[1];
                if (inb(nx, ny) && walk[idx(nx, ny)] && !seen[idx(nx, ny)]) {
                    seen[idx(nx, ny)] = true;
                    q.add(idx(nx, ny));
                }
            }
        }
        return seen[idx(exit[0], exit[1])];
    }
}
