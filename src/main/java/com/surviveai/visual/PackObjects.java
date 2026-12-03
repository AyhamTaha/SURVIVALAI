package com.surviveai.visual;

/**
 * Standing things (trees, rocks, camp, food, dock, boat, flag) as sprites cut from the pack, already doubled
 * to game scale. The anchor is the point that sits on the ground.
 */
public final class PackObjects {
    private PackObjects() {}

    /** Distance in game pixels from the exit cell centre to the boat. */
    public static final int BOAT_OFFSET = 96;

    private static final int S = TileBlit.S;

    public static Sprite of(Obj o, int variant, int frame) {
        int f = Math.floorMod(frame, 3), v = Math.abs(variant);
        return switch (o) {
            case OAK -> swaying(cut(PackFile.NATURE, v % 5 == 0 ? 6 : 0, 0, 2, 2), f);
            case PINE -> swaying(cut(PackFile.NATURE, 2, 0, 2, 2), f);
            case PALM -> swaying(cut(PackFile.DESERT, 10, 4, 2, 2), f);
            case ROCK -> still(cut(PackFile.NATURE, 17 + v % 3, 17, 1, 1));
            case BOULDER -> still(cut(PackFile.NATURE, 15, 14, 2, 2));
            case BUSH -> still(cut(PackFile.NATURE, v % 4, 10, 1, 1));
            case BOG -> still(bog(f));
            case STUMP -> still(cut(PackFile.NATURE, 4, 8, 1, 1));
            case TENT -> still(cut(PackFile.CAMP, 4, 0, 3, 3));
            case CRATE -> still(cut(PackFile.CAMP, 4, 8, 1, 1));
            case FIRE -> still(fire(f));
            case NONE -> throw new IllegalArgumentException("NONE has no sprite");
        };
    }

    /**
     * A tree or boulder that stays inside its own cell, used where a taller one would hide the walkable cell behind it.
     */
    public static Sprite low(Obj o, int variant, int frame) {
        Sprite full = of(o, variant, frame);
        int w = full.width() / 2, h = full.height() / 2;
        int[] px = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                px[y * w + x] = full.argb()[y * 2 * full.width() + x * 2];
            }
        }
        return new Sprite(w, h, w / 2, h - 4, px);
    }

    /** A bush heavy with red berries: the food the player can eat. */
    public static Sprite food() {
        PixelCanvas c = cut(PackFile.NATURE, 1, 10, 1, 1);
        int[][] berries = {{4, 5}, {9, 4}, {6, 9}, {11, 9}, {3, 11}};
        for (int[] b : berries) {
            c.rect(b[0] - 1, b[1], 4, 2, Argb.hex("#3a1620"));
            c.rect(b[0], b[1] - 1, 2, 4, Argb.hex("#3a1620"));
            c.rect(b[0], b[1], 2, 2, Argb.hex("#e0344a"));
            c.px(b[0], b[1], Argb.hex("#ff9aa2"));
        }
        return still(c);
    }

    public static Sprite boat(int frame) {
        PixelCanvas c = cut(PackFile.WATER, 26, 0, 2, 1);
        return new Sprite(c.width() * 2, c.height() * 2, c.width(), 24, TileBlit.doubled(c));
    }

    public static Sprite flag(int frame) {
        PixelCanvas c = cut(PackFile.FLAG_RED, Math.floorMod(frame, 4), 0, 1, 1);
        return new Sprite(32, 32, 12, 28, TileBlit.doubled(c));
    }

    /** A small ground flower, 4 animation frames. */
    public static Sprite flower(int frame) {
        Sprite sheet = PackAssets.load(PackFile.FLOWERS);
        int w = sheet.width() / 4, h = sheet.height();
        PixelCanvas c = new PixelCanvas(w, h);
        TileBlit.region(c, sheet, Math.floorMod(frame, 4) * w, 0, w, h, 0, 0);
        return new Sprite(w * 2, h * 2, w, h * 2 - 2, TileBlit.doubled(c));
    }

    /** Plank jetty from the exit cell three cells toward the water in direction (dx, dy). */
    public static Sprite dock(int dx, int dy) {
        boolean flat = dx != 0;
        PixelCanvas c = new PixelCanvas(flat ? 3 * S : S, flat ? S : 3 * S);
        int plank = Argb.hex("#a8683a"), light = Argb.hex("#c98a50"), dark = Argb.hex("#6e3e22"), ink = Argb.hex("#3a2418");
        for (int i = 0; i < 3 * S; i++) {
            for (int j = 2; j < S - 2; j++) {
                int color = i % 5 == 4 ? dark : j == 3 ? light : j == 2 || j == S - 3 ? ink : plank;
                c.px(flat ? i : j, flat ? j : i, color);
            }
        }
        for (int i = 1; i < 3 * S; i += 15) {
            for (int j : new int[] {1, S - 4}) {
                c.rect(flat ? i : j, flat ? j : i, 3, 3, ink);
                c.px(flat ? i + 1 : j + 1, flat ? j + 1 : i + 1, light);
            }
        }
        int ax = dx < 0 ? 5 * S : S, ay = dy < 0 ? 5 * S : S;
        return new Sprite(c.width() * 2, c.height() * 2, ax, ay, TileBlit.doubled(c));
    }

    private static PixelCanvas cut(PackFile sheet, int tx, int ty, int tw, int th) {
        PixelCanvas c = new PixelCanvas(tw * S, th * S);
        TileBlit.tile(c, sheet, tx, ty, tw, th, 0, 0);
        return c;
    }

    private static PixelCanvas fire(int frame) {
        PixelCanvas c = cut(PackFile.CAMP, 12, 5, 2, 2);
        double lean = frame == 1 ? 1 : frame == 2 ? -1 : 0, tall = frame == 1 ? 11 : frame == 2 ? 9 : 10;
        flame(c, 16 + lean, 20, 6, tall, Argb.hex("#e8461e"));
        flame(c, 16 + lean * .5, 20, 4, tall * .75, Argb.hex("#ff9a1e"));
        flame(c, 16, 20, 2, tall * .45, Argb.hex("#ffec6a"));
        return c;
    }

    /** A murky puddle with rising bubbles. */
    private static PixelCanvas bog(int frame) {
        PixelCanvas c = new PixelCanvas(S, S);
        c.ellipse(8, 11, 7.5, 4.5, Argb.hex("#2a3a2c"));
        c.ellipse(8, 11, 6, 3.3, Argb.hex("#4c6a4e"));
        c.ellipse(7, 10, 3, 1.2, Argb.hex("#6f8f62"));
        int[][] bubbles = {{4, 11}, {10, 12}, {9, 9}};
        int[] b = bubbles[frame];
        c.rect(b[0], b[1] - 1, 2, 2, Argb.hex("#b9d89a"));
        c.rect(12, 2 + frame, 1, 8 - frame, Argb.hex("#5a8a3a"));
        c.rect(12, 1 + frame, 1, 2, Argb.hex("#8a5a32"));
        return c;
    }

    private static void flame(PixelCanvas c, double cx, int base, double half, double height, int color) {
        for (int y = 0; y < height; y++) {
            double w = half * Math.sin(Math.PI * (.25 + .75 * (y / height)));
            for (int x = (int) Math.round(cx - w); x < Math.round(cx + w); x++) {
                c.px(x, base - y, color);
            }
        }
    }

    private static Sprite still(PixelCanvas c) {
        return new Sprite(c.width() * 2, c.height() * 2, c.width(), c.height() * 2 - 4, TileBlit.doubled(c));
    }

    /** Wind: the upper half of a tree shifts one art pixel left or right. */
    private static Sprite swaying(PixelCanvas c, int frame) {
        if (frame == 0) {
            return still(c);
        }
        int shift = frame == 1 ? 1 : -1;
        PixelCanvas out = new PixelCanvas(c.width(), c.height());
        for (int y = 0; y < c.height(); y++) {
            int dx = y < c.height() / 2 ? shift : 0;
            for (int x = 0; x < c.width(); x++) {
                int p = c.get(x - dx, y);
                if ((p >>> 24) != 0) {
                    out.px(x, y, p);
                }
            }
        }
        return still(out);
    }
}
