package com.surviveai.search;

import static com.surviveai.search.SearchTestUtil.assertValidPath;
import static com.surviveai.search.SearchTestUtil.map;
import static com.surviveai.search.SearchTestUtil.p;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;
import com.surviveai.model.TileType;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Properties every algorithm in this project must satisfy (BFS, DFS, Greedy, A*, IDS). */
class SearchAlgorithmContractTest {

    static Stream<SearchAlgorithm> algorithms() {
        return Stream.of(new BreadthFirstSearch(), new DepthFirstSearch(),
                new GreedyBestFirstSearch(), new AStarSearch(), new IterativeDeepeningSearch());
    }

    /** Every algorithm sees the same number of different cells; only IDS expands a cell more than once. */
    private static void assertExpanded(SearchAlgorithm algo, int cells, SearchResult<Position> r) {
        assertEquals(cells, r.explored().stream().distinct().count());
        if (!(algo instanceof IterativeDeepeningSearch)) {
            assertEquals(cells, r.nodesExpanded());
        }
    }

    private static final GameMap OPEN3 = map("""
            S..
            ...
            ..E
            """);

    // Left part (columns 0-1, 6 cells) is separated from the right part by a wall column.
    private static final GameMap SPLIT = map("""
            S.#..
            ..#..
            ..#.E
            """);

    @ParameterizedTest
    @MethodSource("algorithms")
    void findsValidPath(SearchAlgorithm algo) {
        GridSearchProblem problem = GridSearchProblem.forMap(OPEN3);
        SearchResult<Position> r = algo.search(problem);
        assertTrue(r.found());
        assertValidPath(OPEN3, p(0, 0), p(2, 2), r.path());
        assertEquals(r.path().size() - 1, r.pathLength());
        assertTrue(r.pathLength() >= p(0, 0).manhattanTo(p(2, 2)), "no path can beat Manhattan distance");
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void reportsNoPathWhenGoalUnreachable(SearchAlgorithm algo) {
        SearchResult<Position> r = algo.search(GridSearchProblem.forMap(SPLIT));
        assertFalse(r.found());
        assertTrue(r.path().isEmpty());
        assertEquals(-1, r.pathLength());
        assertExpanded(algo, 6, r);   // exactly the 6 reachable cells before giving up
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void blockedStartMeansNotFoundWithoutExpanding(SearchAlgorithm algo) {
        SearchResult<Position> r = algo.search(new GridSearchProblem(SPLIT, p(2, 0), p(4, 2)));
        assertFalse(r.found());
        assertEquals(0, r.nodesExpanded());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void blockedGoalMeansNotFound(SearchAlgorithm algo) {
        SearchResult<Position> r = algo.search(new GridSearchProblem(SPLIT, p(0, 0), p(2, 1)));
        assertFalse(r.found());
        assertExpanded(algo, 6, r);
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void outOfBoundsStartOrGoalIsHandled(SearchAlgorithm algo) {
        SearchResult<Position> badStart = algo.search(new GridSearchProblem(OPEN3, p(-1, 0), p(2, 2)));
        assertFalse(badStart.found());
        assertEquals(0, badStart.nodesExpanded());

        SearchResult<Position> badGoal = algo.search(new GridSearchProblem(OPEN3, p(0, 0), p(9, 9)));
        assertFalse(badGoal.found());
        assertExpanded(algo, 9, badGoal);   // whole open map is explored, goal never found
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void startEqualsGoal(SearchAlgorithm algo) {
        SearchResult<Position> r = algo.search(new GridSearchProblem(OPEN3, p(1, 1), p(1, 1)));
        assertTrue(r.found());
        assertEquals(List.of(p(1, 1)), r.path());
        assertEquals(0, r.pathLength());
        assertEquals(1, r.nodesExpanded());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void worksAlongMapBoundaries(SearchAlgorithm algo) {
        GameMap corridor = map("S...E"); // single row, no surrounding walls
        SearchResult<Position> r = algo.search(GridSearchProblem.forMap(corridor));
        assertTrue(r.found());
        assertEquals(4, r.pathLength());
        assertValidPath(corridor, p(0, 0), p(4, 0), r.path());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void recordsStepsOnlyWhenAsked(SearchAlgorithm algo) {
        GridSearchProblem problem = GridSearchProblem.forMap(OPEN3);

        SearchResult<Position> quiet = algo.search(problem, false);
        assertTrue(quiet.steps().isEmpty());

        SearchResult<Position> loud = algo.search(problem, true);
        assertFalse(loud.steps().isEmpty());
        assertEquals(SearchStep.Type.FRONTIER_ADD, loud.steps().get(0).type());
        assertEquals(p(0, 0), loud.steps().get(0).state());
        long expands = loud.steps().stream().filter(s -> s.type() == SearchStep.Type.EXPAND).count();
        assertEquals(loud.nodesExpanded(), expands);
        // recording must not change the outcome
        assertEquals(quiet.path(), loud.path());
        assertEquals(quiet.explored(), loud.explored());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void isDeterministic(SearchAlgorithm algo) {
        GridSearchProblem problem = GridSearchProblem.forMap(OPEN3);
        SearchResult<Position> a = algo.search(problem);
        SearchResult<Position> b = algo.search(problem);
        assertEquals(a.path(), b.path());
        assertEquals(a.explored(), b.explored());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void exploredEndsWithGoalAndHasNoDuplicates(SearchAlgorithm algo) {
        SearchResult<Position> r = algo.search(GridSearchProblem.forMap(OPEN3));
        assertEquals(p(2, 2), r.explored().get(r.explored().size() - 1));
        if (!(algo instanceof IterativeDeepeningSearch)) {
            assertEquals(r.explored().size(), r.explored().stream().distinct().count());
        }
        assertTrue(r.elapsedNanos() >= 0);
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void handlesLargeOpenMapWithoutStackOverflow(SearchAlgorithm algo) {
        // IDS repeats the search once per depth, so its work grows far faster with map size; it gets a smaller map.
        int n = algo instanceof IterativeDeepeningSearch ? 40 : 300;
        TileType[][] tiles = new TileType[n][n];
        for (TileType[] row : tiles) {
            java.util.Arrays.fill(row, TileType.FLOOR);
        }
        GameMap big = new GameMap(tiles, p(0, 0), p(n - 1, n - 1));
        SearchResult<Position> r = algo.search(GridSearchProblem.forMap(big));
        assertTrue(r.found());
        assertValidPath(big, p(0, 0), p(n - 1, n - 1), r.path());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void level1ExitIsFoundWithValidPath(SearchAlgorithm algo) {
        GameMap level1 = com.surviveai.map.MapLoader.loadResource("/maps/level1.txt");
        SearchResult<Position> r = algo.search(GridSearchProblem.forMap(level1));
        assertTrue(r.found());
        assertValidPath(level1, level1.start(), level1.exit(), r.path());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void nullProblemInputsAreRejectedByAdapter(SearchAlgorithm algo) {
        assertThrows(IllegalArgumentException.class, () -> new GridSearchProblem(null, p(0, 0), p(1, 1)));
        assertThrows(IllegalArgumentException.class, () -> new GridSearchProblem(OPEN3, null, p(1, 1)));
        assertThrows(IllegalArgumentException.class, () -> new GridSearchProblem(OPEN3, p(0, 0), null));
    }
}
