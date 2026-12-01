package com.surviveai.visual;

import java.util.ArrayDeque;

/**
 * Paints the ground of a level from its {@link TerrainMap}: per-ground textures, irregular dithered borders between
 * ground types (the coordinates are warped by noise so borders never follow the cell grid), wet sand and shore
 * darkening, and the data needed to animate the water. Deterministic.
 */
public final class GroundPainter {
    private GroundPainter() {}

    private static final int T = GroundLayer.TILE;

    private static int[] pal(int... rgb) {
        int[] out = new int[rgb.length / 3];
        for (int i = 0; i < out.length; i++) {
            out[i] = Argb.rgb(rgb[i * 3], rgb[i * 3 + 1], rgb[i * 3 + 2]);
        }
        return out;
    }

    private static final int[][] PAL = new int[Ground.values().length][];

    static {
        PAL[Ground.MEADOW.ordinal()] = pal(82, 146, 58, 104, 168, 72, 130, 190, 88);
        PAL[Ground.FOREST.ordinal()] = pal(40, 88, 48, 54, 106, 54, 70, 124, 62);
        PAL[Ground.HIGHLAND.ordinal()] = pal(102, 118, 84, 124, 138, 98, 148, 158, 114);
        PAL[Ground.SAND.ordinal()] = pal(222, 200, 142, 233, 213, 156, 243, 228, 178);
        PAL[Ground.DIRT.ordinal()] = pal(134, 98, 56, 160, 122, 74, 180, 142, 94);
        PAL[Ground.SWAMP.ordinal()] = pal(58, 84, 50, 76, 102, 58, 94, 120, 66);
        PAL[Ground.WATER.ordinal()] = pal(60, 150, 190, 60, 150, 190, 60, 150, 190);
    }

    public static GroundLayer paint(TerrainMap t) {
        int gw = t.width(), gh = t.height(), pw = gw * T, ph = gh * T;
        int[] argb = new int[pw * ph];
        boolean[] water = new boolean[pw * ph];
        float[] depth = new float[pw * ph];
        float[] distW = waterDistance(t);

        for (int y = 0; y < ph; y++) {
            for (int x = 0; x < pw; x++) {
                int p = y * pw + x;
                double wx = x + (Noise.value(x, y, 26, 21) - .5) * 11, wy = y + (Noise.value(x + 500, y, 26, 22) - .5) * 11;
                int tx = clamp((int) Math.floor(wx / T), gw - 1), ty = clamp((int) Math.floor(wy / T), gh - 1);
                Ground gt = t.ground(tx, ty);
                if (gt == Ground.WATER) {
                    water[p] = true;
                    depth[p] = bilinear(distW, gw, gh, wx / T - .5, wy / T - .5);
                    continue;
                }
                double u = ((wx % T) + T) % T, v = ((wy % T) + T) % T;
                int nx = u < 5 ? -1 : u >= T - 5 ? 1 : 0, ny = v < 5 ? -1 : v >= T - 5 ? 1 : 0;
                if (nx != 0 || ny != 0) {
                    int cx = (int) Math.floor(wx / T) + nx, cy = (int) Math.floor(wy / T) + ny;
                    if (cx >= 0 && cy >= 0 && cx < gw && cy < gh) {
                        Ground g2 = t.ground(cx, cy);
                        if (g2 != Ground.WATER && g2 != gt) {
                            double dd = Math.min(nx != 0 ? (nx < 0 ? u : T - 1 - u) : 99, ny != 0 ? (ny < 0 ? v : T - 1 - v) : 99);
                            if (Noise.dither(x, y, (5 - dd) / 10)) {
                                gt = g2;
                            }
                        }
                    }
                }
                int[] pal = PAL[gt.ordinal()];
                double n1 = .6 * Noise.value(x, y, 14, 3) + .4 * Noise.value(x, y, 6, 4), n2 = Noise.value(x, y, 24, 5);
                int c = n1 < .45 ? (Noise.dither(x, y, (n1 - .25) / .2) ? pal[1] : pal[0])
                        : (Noise.dither(x, y, (n1 - .45) / .25) ? pal[2] : pal[1]);
                double h1 = Noise.hash(x, y, 5);
                switch (gt) {
                    case MEADOW -> { if (h1 > .984) c = Argb.rgb(60, 118, 46); else if (h1 < .008) c = Argb.rgb(154, 212, 104); }
                    case FOREST -> {
                        if (h1 > .96) c = Argb.rgb(120, 84, 44); else if (h1 < .02) c = Argb.rgb(32, 70, 40);
                        if (n2 > .66 && Noise.dither(x, y, .5)) c = Argb.rgb(34, 76, 46);
                    }
                    case HIGHLAND -> {
                        if (h1 > .975) c = Argb.rgb(150, 150, 146); else if (h1 < .02) c = Argb.rgb(90, 100, 74);
                        if (n2 > .64 && Noise.dither(x, y, .45)) c = Argb.rgb(150, 148, 98);
                    }
                    case SAND -> { if (h1 > .975) c = Argb.rgb(248, 238, 196); else if (h1 < .012) c = Argb.rgb(188, 164, 108); }
                    case DIRT -> { if (h1 > .95) c = Argb.rgb(200, 170, 120); else if (h1 < .02) c = Argb.rgb(104, 74, 42); }
                    case SWAMP -> {
                        if (n2 > .6 && Noise.dither(x, y, (n2 - .6) / .2)) c = Argb.rgb(52, 62, 42);
                        if (h1 < .02) c = Argb.rgb(64, 104, 110);
                    }
                    default -> { }
                }
                if (gt == Ground.SAND || gt == Ground.MEADOW || gt == Ground.SWAMP || gt == Ground.HIGHLAND) {
                    int nw = (isWater(t, wx + 6, wy) ? 1 : 0) + (isWater(t, wx - 6, wy) ? 1 : 0)
                            + (isWater(t, wx, wy + 6) ? 1 : 0) + (isWater(t, wx, wy - 6) ? 1 : 0);
                    if (nw > 0) {
                        c = gt == Ground.SAND ? Argb.mix(c, Argb.rgb(190, 162, 108), .55) : Argb.mix(c, Argb.rgb(60, 100, 70), .3);
                    }
                }
                double l = 1.1 - (x / (double) pw * .1 + y / (double) ph * .14);
                argb[p] = Argb.scale(c, l);
            }
        }
        return new GroundLayer(pw, ph, argb, water, depth);
    }

    /** Fills {@code out} (same size as the layer) with the animated water at time t seconds; non-water pixels become 0. */
    public static void paintWater(GroundLayer g, double t, int[] out) {
        int pw = g.width();
        for (int y = 0; y < g.height(); y++) {
            for (int x = 0; x < pw; x++) {
                int p = y * pw + x;
                if (!g.water()[p]) {
                    out[p] = 0;
                    continue;
                }
                double dp = g.depth()[p];
                int c = Argb.mix(Argb.rgb(108, 208, 214), Argb.rgb(34, 98, 154), Math.min(1, dp / 3.2));
                double wv = Math.sin(x * .2 + y * .5 + t * 1.7 + Noise.value(x, y, 14, 9) * 6);
                double wv2 = Math.sin(x * .11 - y * .3 + t * 1.1 + Noise.value(x, y, 9, 3) * 5);
                if (wv > .82 || (wv2 > .93 && dp > 1.2)) {
                    c = Argb.shade(c, .22);
                } else if (wv < -.86) {
                    c = Argb.shade(c, -.1);
                }
                if (Noise.hash(x, y, Math.floor(t * 2)) > .997) {
                    c = Argb.rgb(245, 252, 255);
                }
                double foam = .5 + Math.sin(t * 1.8 + y * .1 + x * .06) * .06;
                if (dp < foam) {
                    c = Noise.dither(x, y, .8) ? Argb.rgb(236, 248, 246) : Argb.rgb(182, 228, 232);
                } else if (dp > foam + .1 && dp < foam + .2 && wv > .3 && Noise.dither(x, y, .4)) {
                    c = Argb.rgb(214, 240, 242);
                }
                out[p] = Argb.scale(c, 1.06 - (x / (double) pw * .1 + y / (double) g.height() * .12));
            }
        }
    }

    private static boolean isWater(TerrainMap t, double wx, double wy) {
        int tx = clamp((int) Math.floor(wx / T), t.width() - 1), ty = clamp((int) Math.floor(wy / T), t.height() - 1);
        return t.ground(tx, ty) == Ground.WATER;
    }

    private static int clamp(int v, int max) {
        return Math.max(0, Math.min(max, v));
    }

    /** Distance in cells from the nearest non-water cell, for water cells; 0 for land. */
    static float[] waterDistance(TerrainMap t) {
        int gw = t.width(), gh = t.height();
        float[] d = new float[gw * gh];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int y = 0; y < gh; y++) {
            for (int x = 0; x < gw; x++) {
                if (t.ground(x, y) != Ground.WATER) {
                    q.add(y * gw + x);
                } else {
                    d[y * gw + x] = 999;
                }
            }
        }
        while (!q.isEmpty()) {
            int i = q.poll(), x = i % gw, y = i / gw;
            for (int[] dd : new int[][] {{0, -1}, {1, 0}, {0, 1}, {-1, 0}}) {
                int nx = x + dd[0], ny = y + dd[1];
                if (nx >= 0 && ny >= 0 && nx < gw && ny < gh && d[ny * gw + nx] > d[i] + 1) {
                    d[ny * gw + nx] = d[i] + 1;
                    q.add(ny * gw + nx);
                }
            }
        }
        return d;
    }

    private static float bilinear(float[] arr, int gw, int gh, double fx, double fy) {
        int x0 = (int) Math.floor(fx), y0 = (int) Math.floor(fy);
        double tx = fx - x0, ty = fy - y0;
        return (float) (g(arr, gw, gh, x0, y0) * (1 - tx) * (1 - ty) + g(arr, gw, gh, x0 + 1, y0) * tx * (1 - ty)
                + g(arr, gw, gh, x0, y0 + 1) * (1 - tx) * ty + g(arr, gw, gh, x0 + 1, y0 + 1) * tx * ty);
    }

    private static float g(float[] arr, int gw, int gh, int x, int y) {
        return arr[clamp(y, gh - 1) * gw + clamp(x, gw - 1)];
    }
}
