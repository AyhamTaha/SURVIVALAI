package com.surviveai.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.map.MapLoader;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameMapTest {

    private static final GameMap MAP = MapLoader.parse("""
            #####
            #S..#
            #.#E#
            #####
            """);

    @Test
    void boundsAndWalkability() {
        assertTrue(MAP.inBounds(new Position(0, 0)));
        assertFalse(MAP.inBounds(new Position(5, 0)));
        assertFalse(MAP.inBounds(new Position(0, -1)));
        assertFalse(MAP.isWalkable(new Position(-1, 1)), "out of bounds is not walkable");
        assertFalse(MAP.isWalkable(new Position(0, 0)), "wall");
        assertTrue(MAP.isWalkable(MAP.start()));
        assertThrows(IndexOutOfBoundsException.class, () -> MAP.tileAt(new Position(9, 9)));
    }

    @Test
    void neighborsAreInUpRightDownLeftOrderAndSkipWalls() {
        // (2,1): up is wall, right (3,1) floor, down (2,2) wall, left (1,1) floor
        assertEquals(List.of(new Position(3, 1), new Position(1, 1)), MAP.neighbors(new Position(2, 1)));
        // (1,1): up wall, right (2,1), down (1,2), left wall
        assertEquals(List.of(new Position(2, 1), new Position(1, 2)), MAP.neighbors(new Position(1, 1)));
    }

    @Test
    void positionMoveAndManhattan() {
        Position p = new Position(2, 2);
        assertEquals(new Position(2, 1), p.move(Direction.UP));
        assertEquals(new Position(3, 2), p.move(Direction.RIGHT));
        assertEquals(new Position(2, 3), p.move(Direction.DOWN));
        assertEquals(new Position(1, 2), p.move(Direction.LEFT));
        assertEquals(5, new Position(0, 0).manhattanTo(new Position(2, 3)));
    }

    @Test
    void constructorRejectsStartOnWallOrOutside() {
        TileType[][] t = {{TileType.WALL, TileType.FLOOR}};
        assertThrows(IllegalArgumentException.class, () -> new GameMap(t, new Position(0, 0), new Position(1, 0)));
        assertThrows(IllegalArgumentException.class, () -> new GameMap(t, new Position(1, 0), new Position(5, 0)));
        assertThrows(IllegalArgumentException.class, () -> new GameMap(new TileType[0][0], null, null));
    }

    @Test
    void mapIsDefensivelyCopied() {
        TileType[][] t = {{TileType.FLOOR, TileType.FLOOR}};
        GameMap m = new GameMap(t, new Position(0, 0), new Position(1, 0));
        t[0][1] = TileType.WALL;
        assertTrue(m.isWalkable(new Position(1, 0)));
    }
}
