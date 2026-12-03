package com.surviveai.visual;

/**
 * Which tile of a 4x4 "autotile" block fits a cell, from whether its neighbours are the same terrain.
 * The pack lays each block out the same way: column by left/right neighbours, row by up/down neighbours.
 */
public final class Autotile {
    private Autotile() {}

    public static int col(boolean left, boolean right) {
        return left && right ? 1 : right ? 0 : left ? 2 : 3;
    }

    public static int row(boolean up, boolean down) {
        return up && down ? 1 : down ? 0 : up ? 2 : 3;
    }
}
