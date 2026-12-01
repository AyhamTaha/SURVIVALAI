package com.surviveai.search;

import static com.surviveai.search.SearchTestUtil.map;
import static com.surviveai.search.SearchTestUtil.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class BreadthFirstSearchTest {

    private final BreadthFirstSearch bfs = new BreadthFirstSearch();

    @Test
    void metadata() {
        assertEquals("BFS", bfs.name());
        assertTrue(bfs.guaranteesShortestPath());
    }

    /** Hand trace: layer by layer, neighbors in UP, RIGHT, DOWN, LEFT order. */
    @Test
    void expansionOrderAndTieBreakOnOpenGrid() {
        GameMap open3 = map("""
                S..
                ...
                ..E
                """);
        SearchResult<Position> r = bfs.search(GridSearchProblem.forMap(open3));
        assertEquals(List.of(p(0, 0), p(1, 0), p(0, 1), p(2, 0), p(1, 1), p(0, 2), p(2, 1), p(1, 2), p(2, 2)),
                r.explored());
        // Several shortest paths exist (length 4); the fixed neighbor order picks this one.
        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0), p(2, 1), p(2, 2)), r.path());
        assertEquals(4, r.pathLength());
    }

    @Test
    void findsShortestDetourAroundWall() {
        GameMap m = map("""
                S#E
                .#.
                ...
                """);
        SearchResult<Position> r = bfs.search(GridSearchProblem.forMap(m));
        assertEquals(6, r.pathLength());
    }

    @Test
    void picksShorterOfTwoRoutes() {
        GameMap m = map("""
                S...E
                .###.
                .....
                """);
        assertEquals(4, bfs.search(GridSearchProblem.forMap(m)).pathLength());
    }

    @Test
    void shortestPathEqualsManhattanOnObstacleFreeGrid() {
        GameMap m = map("""
                S.......
                ........
                ........
                .......E
                """);
        SearchResult<Position> r = bfs.search(GridSearchProblem.forMap(m));
        assertEquals(p(0, 0).manhattanTo(p(7, 3)), r.pathLength());
    }

    @Test
    void level1PathIsAtLeastManhattanDistance() {
        GameMap level1 = MapLoader.loadResource("/maps/level1.txt");
        SearchResult<Position> r = bfs.search(GridSearchProblem.forMap(level1));
        assertTrue(r.pathLength() >= level1.start().manhattanTo(level1.exit()));
    }
}
