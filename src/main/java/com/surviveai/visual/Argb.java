package com.surviveai.visual;

/** ARGB color helpers (non-premultiplied, 0xAARRGGBB). */
public final class Argb {
    private Argb() {}

    public static int rgb(int r, int g, int b) {
        return 0xFF000000 | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    /** Parses "#rrggbb". */
    public static int hex(String s) {
        return 0xFF000000 | Integer.parseInt(s.substring(1), 16);
    }

    public static int argb(int a, int rgb) {
        return (clamp(a) << 24) | (rgb & 0xFFFFFF);
    }

    public static int alpha(int c) {
        return c >>> 24;
    }

    /** k &gt; 0 lightens toward white, k &lt; 0 darkens toward black. */
    public static int shade(int c, double k) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        if (k > 0) {
            r += (int) ((255 - r) * k); g += (int) ((255 - g) * k); b += (int) ((255 - b) * k);
        } else {
            r *= 1 + k; g *= 1 + k; b *= 1 + k;
        }
        return (c & 0xFF000000) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    public static int mix(int a, int b, double t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return rgb((int) (ar + (br - ar) * t), (int) (ag + (bg - ag) * t), (int) (ab + (bb - ab) * t));
    }

    /** Multiplies the color channels (lighting). */
    public static int scale(int c, double k) {
        return (c & 0xFF000000) | (clamp((int) (((c >> 16) & 255) * k)) << 16)
                | (clamp((int) (((c >> 8) & 255) * k)) << 8) | clamp((int) ((c & 255) * k));
    }

    /** Composites src over dst (both non-premultiplied). */
    public static int over(int dst, int src) {
        int sa = src >>> 24;
        if (sa == 255) {
            return src;
        }
        if (sa == 0) {
            return dst;
        }
        int da = dst >>> 24;
        double a = sa / 255.0, b = da / 255.0 * (1 - a), oa = a + b;
        if (oa <= 0) {
            return 0;
        }
        int r = (int) ((((src >> 16) & 255) * a + ((dst >> 16) & 255) * b) / oa);
        int g = (int) ((((src >> 8) & 255) * a + ((dst >> 8) & 255) * b) / oa);
        int bl = (int) (((src & 255) * a + (dst & 255) * b) / oa);
        return (clamp((int) Math.round(oa * 255)) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(bl);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
