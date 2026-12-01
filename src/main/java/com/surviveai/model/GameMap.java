package com.surviveai.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Immutable rectangular grid with a start and an exit. Pure model: no JavaFX.
 * Start and exit cells are always walkable floor (food is not placed on them).
 */
public final class GameMap {

    private final TileType[][] tiles; // [y][x]
    private final int width;
    private final int height;
    private final Position start;
    private final Position exit;

    public GameMap(TileType[][] tiles, Position start, Position exit) {
        if (tiles == null || tiles.length == 0 || tiles[0].length == 0) {
            throw new IllegalArgumentException("Map must not be empty");
        }
        this.height = tiles.length;
        this.width = tiles[0].length;
        this.tiles = new TileType[height][width];
        for (int y = 0; y < height; y++) {
            if (tiles[y].length != width) {
                throw new IllegalArgumentException("Map must be rectangular (row " + y + " differs)");
            }
            System.arraycopy(tiles[y], 0, this.tiles[y], 0, width);
        }
        this.start = start;
        this.exit = exit;
        requireWalkableInside(start, "start");
        requireWalkableInside(exit, "exit");
    }

    private void requireWalkableInside(Position p, String name) {
        if (p == null || !inBounds(p)) {
            throw new IllegalArgumentException("Map " + name + " is missing or outside the grid");
        }
        if (!tiles[p.y()][p.x()].isWalkable()) {
            throw new IllegalArgumentException("Map " + name + " " + p + " is on a wall");
        }
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public Position start() {
        return start;
    }

    public Position exit() {
        return exit;
    }

    public boolean inBounds(Position p) {
        return p.x() >= 0 && p.x() < width && p.y() >= 0 && p.y() < height;
    }

    /** Tile at p. Throws if p is out of bounds; use {@link #inBounds} or {@link #isWalkable} first. */
    public TileType tileAt(Position p) {
        if (!inBounds(p)) {
            throw new IndexOutOfBoundsException("Position outside map: " + p);
        }
        return tiles[p.y()][p.x()];
    }

    /** True if p is inside the map and not a wall. Out-of-bounds is simply not walkable. */
    public boolean isWalkable(Position p) {
        return inBounds(p) && tiles[p.y()][p.x()].isWalkable();
    }

    /** Walkable neighbors of p in the fixed order UP, RIGHT, DOWN, LEFT. */
    public List<Position> neighbors(Position p) {
        List<Position> result = new ArrayList<>(4);
        for (Direction d : Direction.values()) {
            Position n = p.move(d);
            if (isWalkable(n)) {
                result.add(n);
            }
        }
        return result;
    }
}
