package com.surviveai.heuristic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.search.BreadthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchResult;
import org.junit.jupiter.api.Test;

class ManhattanHeuristicTest {

    private final ManhattanHeuristic h = new ManhattanHeuristic();

    @Test
    void basicValues() {
        assertEquals(0, h.estimate(new Position(3, 3), new Position(3, 3)));
        assertEquals(5, h.estimate(new Position(0, 0), new Position(2, 3)));
        assertEquals(5, h.estimate(new Position(2, 3), new Position(0, 0)), "symmetric");
    }

    /** Admissible: h(cell) never exceeds the true shortest distance (computed with BFS) on every reachable cell. */
    @Test
    void isAdmissibleOnLevel1() {
        GameMap map = MapLoader.loadResource("/maps/level1.txt");
        Position goal = map.exit();
        BreadthFirstSearch bfs = new BreadthFirstSearch();
        int checked = 0;
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                Position cell = new Position(x, y);
                if (!map.isWalkable(cell)) {
                    continue;
                }
                SearchResult<Position> r = bfs.search(new GridSearchProblem(map, cell, goal));
                if (r.found()) {
                    assertTrue(h.estimate(cell, goal) <= r.pathLength(), "overestimates at " + cell);
                    checked++;
                }
            }
        }
        assertTrue(checked > 50, "should have checked many cells, got " + checked);
    }

    /** Consistent: h(a) <= 1 + h(b) for every move a -> b, and h(goal) = 0. */
    @Test
    void isConsistentOnLevel1() {
        GameMap map = MapLoader.loadResource("/maps/level1.txt");
        Position goal = map.exit();
        assertEquals(0, h.estimate(goal, goal));
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                Position a = new Position(x, y);
                if (!map.isWalkable(a)) {
                    continue;
                }
                for (Position b : map.neighbors(a)) {
                    assertTrue(h.estimate(a, goal) <= 1 + h.estimate(b, goal), "inconsistent " + a + " -> " + b);
                }
            }
        }
    }
}
