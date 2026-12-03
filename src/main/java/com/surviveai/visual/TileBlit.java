package com.surviveai.visual;

/** Copies tiles out of pack sheets into pixel canvases (source tiles are 16x16). */
final class TileBlit {
    private TileBlit() {}

    static final int S = 16;

    /** Draws a block of {@code tw x th} tiles starting at tile (tx, ty) with its top-left at pixel (dx, dy). */
    static void tile(PixelCanvas dst, PackFile sheet, int tx, int ty, int tw, int th, int dx, int dy) {
        region(dst, PackAssets.load(sheet), tx * S, ty * S, tw * S, th * S, dx, dy);
    }

    static void region(PixelCanvas dst, Sprite src, int sx, int sy, int w, int h, int dx, int dy) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int ax = sx + x, ay = sy + y;
                if (ax < src.width() && ay < src.height()) {
                    int c = src.argb()[ay * src.width() + ax];
                    if ((c >>> 24) != 0) {
                        dst.px(dx + x, dy + y, c);
                    }
                }
            }
        }
    }

    /** Every pixel doubled in both directions: the pack's 16 px art becomes the game's 32 px cells. */
    static int[] doubled(PixelCanvas c) {
        int w = c.width(), h = c.height();
        int[] out = new int[w * h * 4];
        for (int y = 0; y < h * 2; y++) {
            for (int x = 0; x < w * 2; x++) {
                out[y * w * 2 + x] = c.data()[(y / 2) * w + x / 2];
            }
        }
        return out;
    }
}
