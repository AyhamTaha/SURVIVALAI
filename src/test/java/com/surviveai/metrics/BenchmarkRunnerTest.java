package com.surviveai.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.map.MapLoader;
import com.surviveai.model.GameMap;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.search.SearchResult;
import com.surviveai.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class BenchmarkRunnerTest {

    private final BenchmarkRunner runner = new BenchmarkRunner(2, 5);

    @Test
    void medianOfOddAndEvenCounts() {
        assertEquals(5, BenchmarkRunner.median(new long[] {9, 1, 5}));
        assertEquals(5, BenchmarkRunner.median(new long[] {4, 6, 100, 1}));   // (4+6)/2
        assertEquals(7, BenchmarkRunner.median(new long[] {7}));
        assertThrows(IllegalArgumentException.class, () -> BenchmarkRunner.median(new long[0]));
    }

    @Test
    void rejectsInvalidRunCounts() {
        assertThrows(IllegalArgumentException.class, () -> new BenchmarkRunner(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> new BenchmarkRunner(0, 0));
    }

    @Test
    void countsMatchDirectSearchesAndOrderIsPreserved() {
        GameMap m = MapLoader.loadResource("/maps/level2.txt");
        GridSearchProblem problem = GridSearchProblem.forMap(m);
        ComparisonReport report = runner.run(problem, SearchAlgorithms.all());

        assertEquals(5, report.stats().size());
        assertEquals(2, report.warmupRuns());
        assertEquals(5, report.measuredRuns());
        for (int i = 0; i < 5; i++) {
            SearchAlgorithm algo = SearchAlgorithms.all().get(i);
            SearchResult<Position> direct = algo.search(problem);
            AlgorithmStats s = report.stats().get(i);
            assertEquals(algo.name(), s.name());
            assertEquals(algo.guaranteesShortestPath(), s.guaranteesShortestPath());
            assertEquals(direct.found(), s.found());
            assertEquals(direct.nodesExpanded(), s.nodesExpanded());
            assertEquals(direct.pathLength(), s.pathLength());
            assertTrue(s.minNanos() <= s.medianNanos());
            assertTrue(s.minNanos() >= 0);
        }
    }

    @Test
    void shortestKnownComesFromGuaranteeingAlgorithmsAndExtraMovesAreNonNegative() {
        ComparisonReport r = runner.run(
                GridSearchProblem.forMap(MapLoader.loadResource("/maps/level3.txt")), SearchAlgorithms.all());
        assertEquals(40, r.shortestKnown());
        for (AlgorithmStats s : r.stats()) {
            assertTrue(r.extraMoves(s) >= 0, s.name());
            if (s.guaranteesShortestPath()) {
                assertEquals(0, r.extraMoves(s), s.name() + " must be optimal");
            }
        }
        AlgorithmStats dfs = r.stats().get(1);
        assertEquals("DFS", dfs.name());
        assertTrue(r.extraMoves(dfs) > 0, "DFS is non-optimal on level 3");
    }

    @Test
    void unreachableGoalGivesNoPathAndNoReference() {
        GameMap split = MapLoader.parse("""
                S.#..
                ..#..
                ..#.E
                """);
        ComparisonReport r = runner.run(GridSearchProblem.forMap(split), SearchAlgorithms.all());
        assertEquals(-1, r.shortestKnown());
        for (AlgorithmStats s : r.stats()) {
            assertFalse(s.found());
            assertEquals(-1, s.pathLength());
            assertEquals(-1, r.extraMoves(s));
            // IDS counts every expansion of every depth limit; the others expand the 6 reachable cells once.
            assertTrue(s.name().equals("IDS") ? s.nodesExpanded() > 6 : s.nodesExpanded() == 6, s.name());
        }
    }

    @Test
    void tableMentionsEveryAlgorithmAndMethod() {
        ComparisonReport r = runner.run(
                GridSearchProblem.forMap(MapLoader.loadResource("/maps/level1.txt")), SearchAlgorithms.all());
        String table = r.toTable();
        for (String name : List.of("BFS", "DFS", "Greedy", "A*", "IDS")) {
            assertTrue(table.contains(name), name);
        }
        assertTrue(table.contains("median of 5 runs after 2 warm-up runs"));
    }
}
