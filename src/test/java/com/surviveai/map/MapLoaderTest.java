package com.surviveai.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MapLoaderTest {

    @Test
    void parsesSmallMap() {
        GameMap m = MapLoader.parse("""
                #####
                #S.F#
                #.#E#
                #####
                """);
        assertEquals(5, m.width());
        assertEquals(4, m.height());
        assertEquals(new Position(1, 1), m.start());
        assertEquals(new Position(3, 2), m.exit());
        assertEquals(TileType.WALL, m.tileAt(new Position(0, 0)));
        assertEquals(TileType.FOOD, m.tileAt(new Position(3, 1)));
        assertEquals(TileType.FLOOR, m.tileAt(m.start()));
    }

    @Test
    void rejectsEmptyText() {
        assertThrows(MapFormatException.class, () -> MapLoader.parse(""));
        assertThrows(MapFormatException.class, () -> MapLoader.parse("   \n "));
        assertThrows(MapFormatException.class, () -> MapLoader.parse(null));
    }

    @Test
    void rejectsRaggedRows() {
        assertThrows(MapFormatException.class, () -> MapLoader.parse("S.E\n.."));
    }

    @Test
    void rejectsUnknownCharacter() {
        assertThrows(MapFormatException.class, () -> MapLoader.parse("S?E"));
    }

    @Test
    void requiresExactlyOneStartAndOneExit() {
        assertThrows(MapFormatException.class, () -> MapLoader.parse("..E"));
        assertThrows(MapFormatException.class, () -> MapLoader.parse("S.."));
        assertThrows(MapFormatException.class, () -> MapLoader.parse("SSE"));
        assertThrows(MapFormatException.class, () -> MapLoader.parse("SEE"));
    }

    @Test
    void missingResourceFailsClearly() {
        assertThrows(MapFormatException.class, () -> MapLoader.loadResource("/maps/does-not-exist.txt"));
    }

    @Test
    void level1LoadsAndExitIsReachable() {
        GameMap m = MapLoader.loadResource("/maps/level1.txt");
        assertEquals(20, m.width());
        assertEquals(13, m.height());
        assertTrue(floodReaches(m, m.start(), m.exit()), "level1 exit must be reachable from start");
    }

    /** Test-only flood fill; real search algorithms come in Milestone 4. */
    private static boolean floodReaches(GameMap m, Position from, Position to) {
        Set<Position> seen = new HashSet<>();
        ArrayDeque<Position> queue = new ArrayDeque<>();
        queue.add(from);
        seen.add(from);
        while (!queue.isEmpty()) {
            Position p = queue.poll();
            if (p.equals(to)) {
                return true;
            }
            for (Position n : m.neighbors(p)) {
                if (seen.add(n)) {
                    queue.add(n);
                }
            }
        }
        return false;
    }
}
