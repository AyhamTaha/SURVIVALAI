package com.surviveai.visual;

import java.util.function.Predicate;

/**
 * Paints a level's whole ground (grass, sand, paths, swamp, water and shores) from the pack tiles.
 * Deterministic and JavaFX-free. Cells are 32x32 pixels in the result; the four water frames differ only
 * in the ripples.
 */
public final class PackGround {
    private PackGround() {}

    private static final int S = TileBlit.S;
    private static final int GRASS_EDGE = Argb.hex("#aabc3a");
    private static final int FOREST_EDGE = Argb.hex("#76a334");
    private static final int GLINT = Argb.hex("#c8f4fa");
    private static final int MOSS = Argb.hex("#4c6a34");
    private static final int MOSS_LIGHT = Argb.hex("#769a3c");

    public static int[] paint(TerrainMap t, int waterFrame) {
        PixelCanvas c = new PixelCanvas(t.width() * S, t.height() * S);
        for (int y = 0; y < t.height(); y++) {
            for (int x = 0; x < t.width(); x++) {
                cell(c, t, x, y, Math.floorMod(waterFrame, 4));
            }
        }
        for (int y = 0; y < t.height(); y++) {
            for (int x = 0; x < t.width(); x++) {
                raggedEdges(c, t, x, y);
            }
        }
        return TileBlit.doubled(c);
    }

    private static void cell(PixelCanvas c, TerrainMap t, int x, int y, int frame) {
        int px = x * S, py = y * S;
        int v = (int) (Noise.hash(x, y, t.seed() * 13 + 5) * 12);
        switch (t.ground(x, y)) {
            case SAND -> {
                floor(c, 0, 5, px, py);
                floor(c, 1, 1, px, py);
                if (v == 0) {
                    floor(c, 1, 4, px, py);
                }
            }
            case FOREST -> {
                floor(c, 11, 12, px, py);
                if (v < 3) {
                    floor(c, 12 + v, 12, px, py);
                }
            }
            case MEADOW -> {
                floor(c, 0, 12, px, py);
                if (v < 3) {
                    floor(c, 1 + v, 12, px, py);
                }
            }
            case HIGHLAND -> floor(c, 12, 15, px, py);
            case DIRT -> {
                floor(c, 0, 12, px, py);
                auto(c, PackFile.FLOOR, 0, 7, t, x, y, g -> g == Ground.DIRT);
            }
            case SWAMP -> {
                floor(c, 0, 12, px, py);
                auto(c, PackFile.FLOOR, 0, 7, t, x, y, g -> g == Ground.SWAMP || g == Ground.WATER || g == Ground.DIRT);
                moss(c, x, y);
            }
            case WATER -> water(c, t, x, y, frame);
        }
    }

    private static void water(PixelCanvas c, TerrainMap t, int x, int y, int frame) {
        int px = x * S, py = y * S;
        boolean beach = false;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (t.inBounds(x + dx, y + dy) && t.ground(x + dx, y + dy) == Ground.SAND) {
                    beach = true;
                }
            }
        }
        floor(c, 0, beach ? 5 : 12, px, py);
        auto(c, PackFile.WATER, 0, beach ? 0 : 6, t, x, y, g -> g == Ground.WATER);
        double r = Noise.hash(x, y, 91);
        if (r < .45) {
            // a short glint that drifts sideways and fades through the four frames
            int phase = (frame + (int) (r * 40)) % 4;
            int gx = px + 2 + (int) (Noise.hash(x, y, 92) * 7) + phase, gy = py + 3 + (int) (Noise.hash(x, y, 93) * 10);
            int length = phase == 3 ? 2 : 3 + phase;
            for (int i = 0; i < length; i++) {
                if (c.get(gx + i, gy) == c.get(px + 8, py + 8)) {
                    c.px(gx + i, gy, GLINT);
                }
            }
        }
    }

    /** Wet green patches that tell swamp mud apart from a dry path. */
    private static void moss(PixelCanvas c, int x, int y) {
        for (int i = 0; i < 4; i++) {
            int mx = x * S + 2 + (int) (Noise.hash(x, y, 120 + i) * 11), my = y * S + 2 + (int) (Noise.hash(x, y, 130 + i) * 11);
            c.rect(mx, my, 3, 2, MOSS);
            c.rect(mx + 1, my - 1, 2, 1, MOSS_LIGHT);
        }
    }

    private static void floor(PixelCanvas c, int tx, int ty, int px, int py) {
        TileBlit.tile(c, PackFile.FLOOR, tx, ty, 1, 1, px, py);
    }

    /** The map edge counts as "same terrain", so shores do not appear along the border. */
    private static void auto(PixelCanvas c, PackFile sheet, int ox, int oy, TerrainMap t, int x, int y, Predicate<Ground> same) {
        boolean l = !t.inBounds(x - 1, y) || same.test(t.ground(x - 1, y));
        boolean r = !t.inBounds(x + 1, y) || same.test(t.ground(x + 1, y));
        boolean u = !t.inBounds(x, y - 1) || same.test(t.ground(x, y - 1));
        boolean d = !t.inBounds(x, y + 1) || same.test(t.ground(x, y + 1));
        TileBlit.tile(c, sheet, ox + Autotile.col(l, r), oy + Autotile.row(u, d), 1, 1, x * S, y * S);
    }

    /** Grass creeping a few uneven pixels into sand, forest into meadow: no straight borders between grounds. */
    private static void raggedEdges(PixelCanvas c, TerrainMap t, int x, int y) {
        Ground here = t.ground(x, y);
        if (here != Ground.SAND && here != Ground.MEADOW && here != Ground.HIGHLAND) {
            return;
        }
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            int nx = x + dirs[i][0], ny = y + dirs[i][1];
            if (!t.inBounds(nx, ny)) {
                continue;
            }
            Ground n = t.ground(nx, ny);
            int color;
            if (here == Ground.SAND && (n == Ground.MEADOW || n == Ground.FOREST || n == Ground.HIGHLAND || n == Ground.DIRT)) {
                color = GRASS_EDGE;
            } else if (here == Ground.MEADOW && n == Ground.FOREST) {
                color = FOREST_EDGE;
            } else if (here == Ground.HIGHLAND && (n == Ground.MEADOW || n == Ground.FOREST)) {
                color = GRASS_EDGE;
            } else {
                continue;
            }
            int depth = 3;
            for (int k = 0; k < S; k++) {
                depth = Math.max(1, Math.min(6, depth + (int) (Noise.hash(x * S + k, y * S + i, 33) * 3) - 1));
                for (int q = 0; q < depth; q++) {
                    int ex = dirs[i][0] != 0 ? (dirs[i][0] < 0 ? q : S - 1 - q) : k;
                    int ey = dirs[i][1] != 0 ? (dirs[i][1] < 0 ? q : S - 1 - q) : k;
                    c.px(x * S + ex, y * S + ey, color);
                }
            }
        }
    }
}
