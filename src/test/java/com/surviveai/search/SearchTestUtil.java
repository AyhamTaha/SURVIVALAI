package com.surviveai.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import java.util.List;

/** Shared helpers for search tests. Test code only. */
final class SearchTestUtil {
    private SearchTestUtil() {}

    static GameMap map(String text) {
        return MapLoader.parse(text);
    }

    static Position p(int x, int y) {
        return new Position(x, y);
    }

    /** Path must start at start, end at goal, move one orthogonal step at a time, and never touch a wall. */
    static void assertValidPath(GameMap map, Position start, Position goal, List<Position> path) {
        assertFalse(path.isEmpty(), "path must not be empty");
        assertEquals(start, path.get(0), "path must begin at start");
        assertEquals(goal, path.get(path.size() - 1), "path must end at goal");
        for (int i = 0; i < path.size(); i++) {
            assertTrue(map.isWalkable(path.get(i)), "path cell " + path.get(i) + " must be walkable");
            if (i > 0) {
                assertEquals(1, path.get(i - 1).manhattanTo(path.get(i)), "consecutive cells must be adjacent");
            }
        }
    }
}
