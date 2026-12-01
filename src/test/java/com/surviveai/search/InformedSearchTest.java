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

/** Greedy Best-First and A* specifics. */
class InformedSearchTest {

    private final GreedyBestFirstSearch greedy = new GreedyBestFirstSearch();
    private final AStarSearch astar = new AStarSearch();
    private final BreadthFirstSearch bfs = new BreadthFirstSearch();

    @Test
    void metadata() {
        assertEquals("Greedy", greedy.name());
        assertFalse(greedy.guaranteesShortestPath(), "Greedy must never claim optimality");
        assertEquals("A*", astar.name());
        assertTrue(astar.guaranteesShortestPath());
    }

    /** Hand trace (see docs/AI_ALGORITHMS.md): goal two cells to the right of the start. */
    @Test
    void informedSearchesHeadStraightForNearbyGoal() {
        GameMap m = map("""
                S.E....
                .......
                .......
                """);
        GridSearchProblem problem = GridSearchProblem.forMap(m);
        SearchResult<Position> a = astar.search(problem);
        SearchResult<Position> g = greedy.search(problem);
        SearchResult<Position> b = bfs.search(problem);

        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0)), a.explored());
        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0)), g.explored());
        assertEquals(List.of(p(0, 0), p(1, 0), p(2, 0)), a.path());
        assertEquals(3, a.nodesExpanded());
        assertEquals(4, b.nodesExpanded(), "BFS also expands (0,1) before reaching the goal");
        assertTrue(a.nodesExpanded() < b.nodesExpanded());
    }

    @Test
    void aStarFindsShortestDetourAroundWall() {
        GameMap m = map("""
                S#E
                .#.
                ...
                """);
        assertEquals(6, astar.search(GridSearchProblem.forMap(m)).pathLength());
    }

    @Test
    void aStarMatchesBfsOnLevel1() {
        GameMap level1 = MapLoader.loadResource("/maps/level1.txt");
        GridSearchProblem problem = GridSearchProblem.forMap(level1);
        assertEquals(bfs.search(problem).pathLength(), astar.search(problem).pathLength());
    }

    /** With h = 0 A* has no guidance and must behave like uniform-cost search: still optimal. */
    @Test
    void aStarWithZeroHeuristicStillOptimal() {
        GameMap m = map("""
                S...#
                .##.#
                ...E.
                """);
        GridSearchProblem noInfo = new GridSearchProblem(m, m.start(), m.exit(), (s, g) -> 0);
        assertEquals(bfs.search(GridSearchProblem.forMap(m)).pathLength(), astar.search(noInfo).pathLength());
    }

    @Test
    void gridProblemExposesManhattanHeuristic() {
        GameMap m = map("""
                S..
                ..E
                """);
        GridSearchProblem problem = GridSearchProblem.forMap(m);
        assertEquals(3, problem.heuristic(p(0, 0)));
        assertEquals(0, problem.heuristic(p(2, 1)));
    }
}
