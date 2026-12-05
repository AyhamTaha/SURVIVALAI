package com.surviveai.metrics;

import java.util.Arrays;

/**
 * Keeps a bar chart readable when one value dwarfs the rest: a largest value more than {@value #TOO_FAR} times the next
 * one is drawn only a little taller than that next one. The chart must then show the real number as text.
 */
public final class BarScale {

    private static final int TOO_FAR = 3;

    private final int cutAbove;
    private final int cutHeight;

    private BarScale(int cutAbove, int cutHeight) {
        this.cutAbove = cutAbove;
        this.cutHeight = cutHeight;
    }

    public static BarScale of(int... values) {
        int[] sorted = values.clone();
        Arrays.sort(sorted);
        int n = sorted.length;
        int next = n > 1 ? sorted[n - 2] : 0;
        if (next <= 0 || sorted[n - 1] <= (long) next * TOO_FAR) {
            return new BarScale(Integer.MAX_VALUE, 0);
        }
        return new BarScale(next * TOO_FAR, next * 7 / 5);
    }

    public boolean isCut(int value) {
        return value > cutAbove;
    }

    public int height(int value) {
        return isCut(value) ? cutHeight : value;
    }
}
