package com.surviveai.model;

/** Immutable grid coordinate. x grows to the right, y grows downward (row index). */
public record Position(int x, int y) {

    public Position move(Direction d) {
        return new Position(x + d.dx(), y + d.dy());
    }

    /** Manhattan distance: |dx| + |dy|. Used later as the search heuristic. */
    public int manhattanTo(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
}
