package com.surviveai.visual;

/**
 * The painted ground of a whole level at 32 pixels per cell.
 *
 * @param argb  ground pixels (water pixels are 0 here; the water is animated separately)
 * @param water true where a pixel is water
 * @param depth for water pixels: distance from the shore in cells (0 at the shore, growing outward)
 */
public record GroundLayer(int width, int height, int[] argb, boolean[] water, float[] depth) {
    public static final int TILE = 32;
}
