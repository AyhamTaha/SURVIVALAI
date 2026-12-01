package com.surviveai.visual;

import java.util.Arrays;

/** A small software pixel canvas (ARGB ints) used to paint sprites without any JavaFX dependency. */
public final class PixelCanvas {

    @FunctionalInterface
    public interface Mask {
        boolean test(int x, int y);
    }

    private final int w;
    private final int h;
    private final int[] px;

    public PixelCanvas(int w, int h) {
        this(w, h, new int[w * h]);
    }

    /** Wraps an existing pixel array (painting then modifies that array). */
    public PixelCanvas(int w, int h, int[] data) {
        if (data.length != w * h) {
            throw new IllegalArgumentException("pixel array has the wrong size");
        }
        this.w = w;
        this.h = h;
        this.px = data;
    }

    public int width() {
        return w;
    }

    public int height() {
        return h;
    }

    public int[] data() {
        return px;
    }

    public int get(int x, int y) {
        return inside(x, y) ? px[y * w + x] : 0;
    }

    public boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < w && y < h;
    }

    public void clear() {
        Arrays.fill(px, 0);
    }

    /** Sets a pixel; translucent colors are composited over what is there. */
    public void px(int x, int y, int c) {
        if (!inside(x, y)) {
            return;
        }
        px[y * w + x] = (c >>> 24) == 255 ? c : Argb.over(px[y * w + x], c);
    }

    public void clearPx(int x, int y) {
        if (inside(x, y)) {
            px[y * w + x] = 0;
        }
    }

    public void rect(int x, int y, int rw, int rh, int c) {
        for (int yy = y; yy < y + rh; yy++) {
            for (int xx = x; xx < x + rw; xx++) {
                px(xx, yy, c);
            }
        }
    }

    public void clearRect(int x, int y, int rw, int rh) {
        for (int yy = y; yy < y + rh; yy++) {
            for (int xx = x; xx < x + rw; xx++) {
                clearPx(xx, yy);
            }
        }
    }

    public void ellipse(double cx, double cy, double rx, double ry, int c) {
        ellipse(cx, cy, rx, ry, c, null);
    }

    public void ellipse(double cx, double cy, double rx, double ry, int c, Mask mask) {
        for (int y = (int) Math.floor(cy - ry); y <= (int) Math.ceil(cy + ry); y++) {
            for (int x = (int) Math.floor(cx - rx - 1); x <= (int) Math.ceil(cx + rx); x++) {
                double dx = (x + .5 - cx) / rx, dy = (y + .5 - cy) / ry;
                if (dx * dx + dy * dy <= 1 && (mask == null || mask.test(x, y))) {
                    px(x, y, c);
                }
            }
        }
    }

    public void disc(double cx, double cy, double r, int c) {
        ellipse(cx, cy, r + .3, r + .3, c);
    }

    /** Fills every pixel for which {@code inside} is true. */
    public void fill(Mask inside, int c, Mask extra) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (inside.test(x, y) && (extra == null || extra.test(x, y))) {
                    px(x, y, c);
                }
            }
        }
    }

    /** Draws another canvas at (x, y) with alpha compositing. */
    public void blit(PixelCanvas src, int x, int y) {
        for (int yy = 0; yy < src.h; yy++) {
            for (int xx = 0; xx < src.w; xx++) {
                int c = src.px[yy * src.w + xx];
                if ((c >>> 24) != 0) {
                    px(x + xx, y + yy, c);
                }
            }
        }
    }

    /** Soft ground shadow: a dithered translucent ellipse. */
    public void shadow(double cx, double cy, double rx, double ry) {
        ellipse(cx, cy, rx, ry, Argb.argb(66, 0x0E1A0E));
        ellipse(cx - 1, cy, Math.max(1, rx - 3), Math.max(1, ry - 1), Argb.argb(46, 0x0E1A0E));
    }

    /** Mirrors the canvas left-right. */
    public PixelCanvas flipped() {
        PixelCanvas out = new PixelCanvas(w, h);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out.px[y * w + (w - 1 - x)] = px[y * w + x];
            }
        }
        return out;
    }

    public boolean isBlank() {
        for (int c : px) {
            if ((c >>> 24) != 0) {
                return false;
            }
        }
        return true;
    }
}
