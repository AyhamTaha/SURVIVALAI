package com.surviveai.model;

/** Terrain of a single cell. Start and exit are stored on the map, not as tile types. */
public enum TileType {
    FLOOR(true), WALL(false), FOOD(true);

    private final boolean walkable;

    TileType(boolean walkable) {
        this.walkable = walkable;
    }

    public boolean isWalkable() {
        return walkable;
    }
}
