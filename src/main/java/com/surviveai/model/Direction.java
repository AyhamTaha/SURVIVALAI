package com.surviveai.model;

/**
 * The four movement directions. Declaration order (UP, RIGHT, DOWN, LEFT) is the
 * project-wide neighbor order used by every search algorithm.
 */
public enum Direction {
    UP(0, -1), RIGHT(1, 0), DOWN(0, 1), LEFT(-1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Direction of the single step from a to b, or null if they are not orthogonally adjacent. */
    public static Direction between(Position a, Position b) {
        for (Direction d : values()) {
            if (a.move(d).equals(b)) {
                return d;
            }
        }
        return null;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }
}
