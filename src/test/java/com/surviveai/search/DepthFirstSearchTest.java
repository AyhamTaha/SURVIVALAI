package com.surviveai.search;

import static com.surviveai.search.SearchTestUtil.map;
import static com.surviveai.search.SearchTestUtil.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class DepthFirstSearchTest {

    private final DepthFirstSearch dfs = new DepthFirstSearch();
    private final BreadthFirstSearch bfs = new BreadthFirstSearch();

    @Test
    void metadata() {
        assertEquals("DFS", dfs.name());
        assertFalse(dfs.guaranteesShortestPath(), "DFS must never claim optimality");
    }

    /**
     * Hand trace on an open 3x3 grid, start (0,0), goal (0,2) (shortest path: 2 moves).
     * DFS dives right/down first and wraps around the whole grid before reaching the goal.
     */
    @Test
    void divesDeepAndReturnsNonOptimalPath() {
        GameMap open3 = map("""
                S..
                ...
                ..E
                """);
        GridSearchProblem problem = new GridSearchProblem(open3, p(0, 0), p(0, 2));
        SearchResult<Position> r = dfs.search(problem);

        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0), p(2, 1), p(2, 2), p(1, 2), p(1, 1), p(0, 1), p(0, 2)),
                r.explored());
        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0), p(2, 1), p(2, 2), p(1, 2), p(1, 1), p(0, 1), p(0, 2)),
                r.path());
        assertEquals(8, r.pathLength());

        int shortest = bfs.search(problem).pathLength();
        assertEquals(2, shortest);
        assertTrue(r.pathLength() > shortest, "DFS path is longer than the shortest path here");
    }

    @Test
    void pathIsNeverShorterThanBfsOnLevel1() {
        GameMap level1 = MapLoader.loadResource("/maps/level1.txt");
        GridSearchProblem problem = GridSearchProblem.forMap(level1);
        SearchResult<Position> d = dfs.search(problem);
        SearchResult<Position> b = bfs.search(problem);
        assertTrue(d.found());
        assertTrue(d.pathLength() >= b.pathLength());
    }
}
