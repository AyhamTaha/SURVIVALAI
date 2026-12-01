package com.surviveai.visual;

/**
 * Pixel-art objects of the island, painted in code (original work). Every sprite is deterministic for
 * (kind, variant, frame). Frames 0..2 are animation steps (tree sway, flame flicker, flag wave).
 * The sprite anchor is the point on the ground the object stands on.
 */
public final class ObjectSprites {
    private ObjectSprites() {}

    public static final int FRAMES = 3;

    private static int c(String hex) {
        return Argb.hex(hex);
    }

    public static Sprite of(Obj kind, int variant, int frame) {
        return switch (kind) {
            case OAK -> oak(variant, frame);
            case PINE -> pine(variant, frame);
            case PALM -> palm(variant, frame);
            case ROCK -> rock(variant, false);
            case BOULDER -> rock(variant, true);
            case BUSH -> bush(false);
            case BOG -> bog(frame);
            case STUMP -> stump();
            case TENT -> tent();
            case CRATE -> crate();
            case FIRE -> campfire(frame);
            case NONE -> throw new IllegalArgumentException("NONE has no sprite");
        };
    }

    private static Sprite make(int w, int h, int ax, int ay, java.util.function.Consumer<PixelCanvas> paint) {
        PixelCanvas cv = new PixelCanvas(w, h);
        paint.accept(cv);
        return new Sprite(w, h, ax, ay, cv.data());
    }

    private static int swayOf(int frame) {
        return frame == 1 ? 1 : frame == 2 ? -1 : 0;
    }

    public static Sprite oak(int variant, int frame) {
        return make(88, 104, 44, 98, cv -> {
            int ax = 44, ay = 98, sw = swayOf(frame), s = Math.floorMod(variant, 99);
            cv.shadow(ax + 6, ay, 17, 5);
            cv.rect(ax - 4, ay - 20, 8, 20, c("#6b4a2b")); cv.rect(ax + 1, ay - 20, 3, 20, c("#4a3320")); cv.rect(ax - 4, ay - 20, 1, 20, c("#8b6540"));
            cv.rect(ax - 8, ay - 3, 5, 3, c("#6b4a2b")); cv.rect(ax + 3, ay - 3, 6, 3, c("#4a3320"));
            int[][] tints = {{43, 98, 52}, {52, 108, 50}, {40, 92, 58}};
            int[] tint = tints[Math.floorMod(variant, 3)];
            int[][] discs = {{0, -44, 14}, {-12, -34, 11}, {12, -35, 11}, {0, -28, 13}, {-6, -54, 9}, {7, -51, 9}};
            for (int[] d : discs) cv.disc(ax + d[0] + sw, ay + d[1], d[2] + 1, c("#16301e"));
            for (int[] d : discs) cv.disc(ax + d[0] + sw, ay + d[1], d[2], Argb.rgb(tint[0], tint[1], tint[2]));
            for (int[] d : discs) cv.disc(ax + d[0] - 3 + sw, ay + d[1] - 3, Math.max(2, d[2] - 4), Argb.rgb((int) (tint[0] * 1.3), (int) (tint[1] * 1.3), (int) (tint[2] * 1.3)));
            for (int[] d : discs) cv.disc(ax + d[0] - 5 + sw, ay + d[1] - 5, Math.max(1, d[2] - 8), Argb.rgb((int) (tint[0] * 1.65), (int) (tint[1] * 1.65), (int) (tint[2] * 1.65)));
            for (int i = 0; i < 90; i++) {
                double a = Noise.hash(i, s, 1) * 6.28, rr = Noise.hash(i, s, 2) * 22;
                cv.px((int) (ax + sw + Math.cos(a) * rr), (int) (ay - 42 + Math.sin(a) * rr * .9),
                        Noise.hash(i, s, 3) > .55 ? Argb.rgb((int) (tint[0] * .62), (int) (tint[1] * .62), (int) (tint[2] * .62)) : Argb.rgb((int) Math.min(255, tint[0] * 1.9), (int) Math.min(255, tint[1] * 1.9), (int) Math.min(255, tint[2] * 1.9)));
            }
        });
    }

    public static Sprite pine(int variant, int frame) {
        return make(64, 96, 32, 90, cv -> {
            int ax = 32, ay = 90, sw = swayOf(frame), s = Math.floorMod(variant, 99);
            cv.shadow(ax + 6, ay, 13, 4);
            cv.rect(ax - 3, ay - 12, 6, 12, c("#5a3b22")); cv.rect(ax + 1, ay - 12, 2, 12, c("#3d2814"));
            for (int k = 0; k < 5; k++) {
                int ty = ay - 10 - k * 12, hw = 17 - k * 3, off = Math.round(sw * (k + 1) / 5f);
                for (int r = 0; r < 16; r++) {
                    int w = (int) Math.round(hw * (r + 2) / 17.0 + (r % 4 == 3 ? 1 : 0)), yy = ty - 15 + r + 8;
                    cv.rect(ax - w + off, yy, w, 1, r < 6 ? c("#4aa35c") : c("#37894c"));
                    cv.rect(ax + off, yy, w, 1, r < 6 ? c("#2d7a43") : c("#256a3a"));
                    cv.px(ax - w - 1 + off, yy, c("#12301c")); cv.px(ax + w + off, yy, c("#12301c"));
                    if (Noise.hash(r, k + s, 4) > .6) cv.px(ax - w + 3 + off, yy, c("#6cc07a"));
                }
            }
        });
    }

    public static Sprite palm(int variant, int frame) {
        return make(80, 80, 28, 74, cv -> {
            int ax = 28, ay = 74;
            double t = frame * 2.1;
            cv.shadow(ax + 9, ay, 13, 3);
            int[][] pts = new int[19][2];
            for (int i = 0; i <= 18; i++) { double u = i / 18.0; pts[i][0] = (int) (ax + Math.sin(u * 1.3) * 10 * u); pts[i][1] = (int) (ay - u * 46); }
            for (int i = 0; i <= 18; i++) {
                cv.rect(pts[i][0] - 2, pts[i][1] - 1, 4, 3, i % 3 == 0 ? c("#8a6a45") : c("#a47f54")); cv.px(pts[i][0] + 1, pts[i][1], c("#6b4e30")); cv.px(pts[i][0] - 2, pts[i][1] + 1, c("#c09a68"));
            }
            int[] top = pts[18];
            double[] angles = {-2.8, -2.25, -1.7, -1.1, -.5, .05};
            for (int j = 0; j < angles.length; j++) {
                for (int k = 0; k < 18; k++) {
                    double u = k / 17.0, a = angles[j];
                    double fx = top[0] + Math.cos(a) * u * 20, fy = top[1] + Math.sin(a) * u * 10 + u * u * 13 + Math.sin(t + j + variant) * 1.1 * u;
                    cv.disc(fx, fy, 1.8 - u * .7, k < 9 ? c("#3f9b4b") : c("#2d7a3b")); cv.px((int) fx, (int) fy - 1, c("#7fd17f"));
                }
            }
            cv.disc(top[0] - 1, top[1] + 3, 1.7, c("#4d321d")); cv.disc(top[0] + 2, top[1] + 3, 1.7, c("#4d321d"));
        });
    }

    public static Sprite rock(int variant, boolean big) {
        return make(56, 40, 28, 34, cv -> {
            int ax = 28, ay = 34;
            double k = big ? 1.4 : 1;
            cv.shadow(ax + 3, ay, 11 * k, 3);
            double[][] parts = {{0, -6, 8, 6}, {-7, -3, 5, 4}, {7, -3, 5, 4}};
            for (double[] p : parts) cv.ellipse(ax + p[0] * k, ay + p[1] * k, p[2] * k + 1, p[3] * k + 1, c("#23262c"));
            for (double[] p : parts) cv.ellipse(ax + p[0] * k, ay + p[1] * k, p[2] * k, p[3] * k, c("#7a808a"));
            for (double[] p : parts) cv.ellipse(ax + p[0] * k - 2, ay + p[1] * k - 2, p[2] * k * .6, p[3] * k * .5, c("#a5acb7"));
            cv.ellipse(ax + 4 * k, ay - 2 * k, 4 * k, 2 * k, c("#575d68"));
            for (int i = 0; i < 9; i++) cv.px((int) (ax - 5 * k + Noise.hash(i, variant, 1) * 10 * k), (int) (ay - 11 * k + Noise.hash(i, variant, 2) * 3), c("#5d9446"));
        });
    }

    public static Sprite bush(boolean berries) {
        return make(40, 36, 20, 30, cv -> {
            int ax = 20, ay = 30;
            cv.shadow(ax + 3, ay, 11, 3);
            int[][] d = {{-5, -6, 6}, {5, -6, 6}, {0, -9, 7}, {0, -4, 6}};
            for (int[] q : d) cv.disc(ax + q[0], ay + q[1], q[2] + 1, c("#16301e"));
            for (int[] q : d) cv.disc(ax + q[0], ay + q[1], q[2], c("#2d7a3b"));
            for (int[] q : d) cv.disc(ax + q[0] - 2, ay + q[1] - 2, q[2] - 3, c("#4aa04f"));
            for (int[] q : d) cv.disc(ax + q[0] - 3, ay + q[1] - 3, q[2] - 5, c("#74c66d"));
            if (berries) {
                for (int i = 0; i < 9; i++) {
                    int bx = (int) (ax - 8 + Noise.hash(i, 4, 1) * 16), by = (int) (ay - 12 + Noise.hash(i, 4, 2) * 10);
                    cv.rect(bx, by, 2, 2, c("#d9382f")); cv.px(bx, by, c("#ff8a7a"));
                }
            }
        });
    }

    /** Food: a berry bush. */
    public static Sprite foodBush() {
        return bush(true);
    }

    public static Sprite bog(int frame) {
        return make(48, 40, 24, 34, cv -> {
            int ax = 24, ay = 34;
            cv.ellipse(ax, ay - 4, 14, 7, c("#2a3a2a")); cv.ellipse(ax, ay - 4, 13, 6, c("#3b5a58")); cv.ellipse(ax - 2, ay - 5, 9, 3, c("#4f7a76"));
            if (frame == 1) cv.ellipse(ax + 3, ay - 4, 4, 1, Argb.argb(130, 0xD2F0F0));
            cv.disc(ax - 6, ay - 4, 3, c("#3f8a47")); cv.px(ax - 5, ay - 5, c("#ffb3d1"));
            cv.rect(ax + 6, ay - 14, 1, 10, c("#5a8a3a")); cv.rect(ax + 6, ay - 16, 1, 4, c("#6b4a2b")); cv.rect(ax + 9, ay - 11, 1, 7, c("#5a8a3a"));
        });
    }

    public static Sprite stump() {
        return make(32, 28, 16, 24, cv -> {
            int ax = 16, ay = 24;
            cv.shadow(ax + 2, ay, 9, 2);
            cv.rect(ax - 6, ay - 9, 12, 9, c("#6b4a2b")); cv.rect(ax - 6, ay - 9, 12, 2, c("#9a7144")); cv.rect(ax + 2, ay - 7, 4, 7, c("#4a3320"));
            cv.ellipse(ax, ay - 9, 6, 2, c("#c9a06a")); cv.px(ax - 1, ay - 9, c("#8a6238")); cv.px(ax + 1, ay - 9, c("#8a6238"));
            cv.px(ax - 2, ay - 11, c("#5d9446")); cv.px(ax - 1, ay - 11, c("#5d9446"));
        });
    }

    public static Sprite tent() {
        return make(72, 48, 36, 42, cv -> {
            int ax = 36, ay = 42;
            cv.shadow(ax + 8, ay, 22, 4);
            for (int r = 0; r < 30; r++) {
                int w = (int) Math.round(r * .62 + 1);
                cv.rect(ax - w, ay - 30 + r, w, 1, c("#ece0c3")); cv.rect(ax, ay - 30 + r, w, 1, c("#cbbd9c"));
                cv.px(ax - w - 1, ay - 30 + r, c("#2a2622")); cv.px(ax + w, ay - 30 + r, c("#2a2622"));
            }
            cv.rect(ax - 1, ay - 30, 2, 30, c("#e3d5b4"));
            for (int r = 7; r < 30; r += 7) cv.rect(ax - (int) Math.round(r * .62), ay - 30 + r, (int) Math.round(r * 1.24) + 1, 1, c("#b3392e"));
            for (int r = 15; r < 30; r++) { int w = (int) Math.round((r - 15) * .42); cv.rect(ax - w, ay - 30 + r, w * 2 + 1, 1, c("#2f2a25")); }
            cv.rect(ax - 21, ay - 2, 3, 3, c("#5a3b22")); cv.rect(ax + 18, ay - 2, 3, 3, c("#5a3b22"));
            cv.px(ax, ay - 31, c("#f2c14e")); cv.px(ax, ay - 32, c("#f2c14e")); cv.px(ax + 1, ay - 32, c("#f2c14e"));
        });
    }

    public static Sprite crate() {
        return make(32, 28, 16, 24, cv -> {
            int ax = 16, ay = 24;
            cv.shadow(ax + 3, ay, 9, 2);
            cv.rect(ax - 7, ay - 11, 14, 11, c("#9a6b3a")); cv.rect(ax - 7, ay - 11, 14, 2, c("#bd8a50")); cv.rect(ax - 7, ay - 1, 14, 1, c("#4a3118"));
            cv.rect(ax - 7, ay - 11, 2, 11, c("#5d3f22")); cv.rect(ax + 5, ay - 11, 2, 11, c("#5d3f22"));
            for (int i = 0; i < 6; i++) cv.px(ax - 5 + i * 2, ay - 6, c("#6f4b28"));
        });
    }

    /** Campfire with 3 flicker frames. */
    public static Sprite campfire(int frame) {
        return make(48, 56, 24, 50, cv -> {
            int ax = 24, ay = 50;
            double f = Math.sin(frame * 2.1) * 1.2, f2 = Math.sin(frame * 2.1 + 2) * 1.2;
            cv.shadow(ax + 3, ay, 11, 3);
            for (int i = 0; i < 8; i++) { double a = i / 8.0 * 6.28; cv.disc(ax + Math.cos(a) * 8, ay - 3 + Math.sin(a) * 3.2, 2.4, i % 2 == 1 ? c("#747b86") : c("#8f96a1")); }
            cv.rect(ax - 7, ay - 5, 14, 3, c("#6b4528")); cv.rect(ax - 6, ay - 9, 3, 7, c("#80532f")); cv.rect(ax + 3, ay - 9, 3, 7, c("#80532f"));
            int[] cols = {c("#ff7a1a"), c("#ffb62e"), c("#fff1a8")};
            int[] ws = {8, 5, 3}, hs = {15, 11, 7};
            for (int l = 0; l < 3; l++) {
                for (int r = 0; r < hs[l]; r++) {
                    int ww = Math.max(1, (int) Math.round(ws[l] * (1 - r / (double) hs[l])));
                    cv.rect(ax - ww + (r > 4 ? (int) Math.round(f * r / 8) : 0), ay - 9 - r, ww * 2, 1, cols[l]);
                }
            }
            cv.px((int) (ax + f2 * 2), (int) (ay - 26 - Math.abs(f) * 2), c("#ffd27a")); cv.px((int) (ax - f * 2), (int) (ay - 31 - Math.abs(f2) * 2), c("#ffb05a"));
        });
    }

    /** A plank pier from the center of the exit cell toward the water (dx, dy is a unit direction). */
    public static Sprite dock(int dx, int dy) {
        int size = 140, a = size / 2;
        return make(size, size, a, a, cv -> {
            for (int i = 0; i < 5; i++) {
                int px = a + dx * (14 + i * 7), py = a + dy * (14 + i * 7);
                if (dx != 0) {
                    cv.rect(px - 3, py - 8, 7, 16, i % 2 == 1 ? c("#9a6b3a") : c("#a8763f")); cv.rect(px - 3, py - 8, 7, 1, c("#c79258")); cv.rect(px - 3, py + 7, 7, 1, c("#4a3118"));
                } else {
                    cv.rect(px - 8, py - 3, 16, 7, i % 2 == 1 ? c("#9a6b3a") : c("#a8763f")); cv.rect(px - 8, py - 3, 1, 7, c("#c79258")); cv.rect(px + 7, py - 3, 1, 7, c("#4a3118"));
                }
            }
        });
    }

    /** Distance from the exit cell center to the boat along the dock direction. */
    public static final int BOAT_OFFSET = 14 + 5 * 7 + 10;

    public static Sprite boat(int frame) {
        return make(60, 56, 30, 40, cv -> {
            int ax = 30, ay = 40;
            cv.ellipse(ax, ay + 3, 24, 6, Argb.argb(80, 0xFFFFFF)); cv.ellipse(ax, ay, 22, 6, c("#23262c")); cv.ellipse(ax, ay, 21, 5, c("#8a5a30")); cv.ellipse(ax, ay - 1, 20, 3, c("#b0763e"));
            cv.rect(ax - 18, ay - 2, 36, 1, c("#d6a066")); cv.rect(ax - 1, ay - 32, 2, 30, c("#5d3f22"));
            for (int r = 0; r < 13; r++) {
                int w = (int) Math.round(13 * (1 - Math.abs(r - 6) / 7.0)) + 2 + swayOf(frame) * (r > 6 ? 1 : 0);
                cv.rect(ax + 1, ay - 32 + r, w, 1, r % 4 == 2 ? c("#c8962f") : c("#f2c14e"));
            }
        });
    }

    /** The exit flag used by levels without water. */
    public static Sprite flag(int frame) {
        return make(32, 48, 10, 44, cv -> {
            int ax = 10, ay = 44;
            cv.shadow(ax + 2, ay, 7, 2);
            cv.rect(ax - 1, ay - 38, 2, 38, c("#6b4a2b"));
            for (int r = 0; r < 14; r++) {
                int w = 14 - (int) Math.abs(r - 6) + swayOf(frame) * (r > 4 ? 1 : 0);
                cv.rect(ax + 1, ay - 38 + r, Math.max(2, w), 1, r % 5 == 2 ? c("#c8962f") : c("#f2c14e"));
            }
            cv.rect(ax - 4, ay - 3, 9, 3, c("#8a8f98")); cv.rect(ax - 3, ay - 4, 7, 1, c("#a9aeb6"));
        });
    }
}
