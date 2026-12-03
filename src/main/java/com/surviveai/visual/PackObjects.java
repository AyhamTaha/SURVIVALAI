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
            case OAK -> swaying(cut(PackFile.NATURE, v % 3 == 0 ? 6 : 0, 0, 2, 2), f);
            case PINE -> swaying(cut(PackFile.NATURE, 2, 0, 2, 2), f);
            case PALM -> swaying(cut(PackFile.DESERT, 10, 4, 2, 2), f);
            case ROCK -> still(cut(PackFile.NATURE, 4 + v % 3, 14, 1, 1));
            case BOULDER -> still(cut(PackFile.NATURE, 16, 8, 2, 2));
            case BUSH -> still(cut(PackFile.NATURE, v % 4, 10, 1, 1));
            case BOG -> still(cut(PackFile.NATURE, 8, 12, 1, 1));
            case STUMP -> still(cut(PackFile.NATURE, 4, 8, 1, 1));
            case TENT -> still(cut(PackFile.CAMP, 4, 0, 3, 3));
            case CRATE -> still(cut(PackFile.CAMP, 4, 8, 1, 1));
            case FIRE -> still(fire(f));
            case NONE -> throw new IllegalArgumentException("NONE has no sprite");
        };
    }

    /** A berry bush with a nut on it: the food the player can eat. */
    public static Sprite food() {
        PixelCanvas c = new PixelCanvas(S, 20);
        TileBlit.tile(c, PackFile.NATURE, 4, 17, 1, 1, 0, 4);
        Sprite nut = PackAssets.load(PackFile.NUT);
        // the nut sheet is larger than we need: sample it down into a 12x12 badge
        for (int y = 0; y < 12; y++) {
            for (int x = 0; x < 12; x++) {
                int p = nut.argb()[(y * nut.height() / 12) * nut.width() + x * nut.width() / 12];
                if ((p >>> 24) != 0) {
                    c.px(x + 2, y, p);
                }
            }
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
