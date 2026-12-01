package com.surviveai.visual;

/** Deterministic hash and value noise (no state, no randomness): the same input always paints the same pixel. */
public final class Noise {
    private Noise() {}

    private static final int[][] BAYER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};

    /** Hash to [0,1). */
    public static double hash(double x, double y, double s) {
        double v = Math.sin(x * 127.1 + y * 311.7 + s * 74.7) * 43758.5453;
        return v - Math.floor(v);
    }

    /** Smooth value noise at the given feature size. */
    public static double value(double x, double y, double scale, double seed) {
        double gx = x / scale, gy = y / scale;
        double x0 = Math.floor(gx), y0 = Math.floor(gy), fx = gx - x0, fy = gy - y0;
        double sx = fx * fx * (3 - 2 * fx), sy = fy * fy * (3 - 2 * fy);
        double a = hash(x0, y0, seed), b = hash(x0 + 1, y0, seed), c = hash(x0, y0 + 1, seed), d = hash(x0 + 1, y0 + 1, seed);
        return a + (b - a) * sx + (c - a) * sy + (a - b - c + d) * sx * sy;
    }

    /** Ordered (Bayer) dithering: true more often as t grows from 0 to 1. */
    public static boolean dither(int x, int y, double t) {
        return (BAYER[y & 3][x & 3] + .5) / 16 < t;
    }
}
