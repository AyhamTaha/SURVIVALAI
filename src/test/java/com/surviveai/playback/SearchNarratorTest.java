package com.surviveai.playback;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.surviveai.level.PlayableLevel;
import com.surviveai.level.PlayableLevels;
import com.surviveai.map.MapLoader;
import com.surviveai.model.Position;
import com.surviveai.search.AStarSearch;
import com.surviveai.search.DepthFirstSearch;
import com.surviveai.search.GridSearchProblem;
import com.surviveai.search.SearchAlgorithm;
import com.surviveai.search.SearchAlgorithms;
import com.surviveai.search.SearchResult;
import org.junit.jupiter.api.Test;

class SearchNarratorTest {

    private static SearchNarrator narrator(SearchAlgorithm algo, GridSearchProblem problem) {
        return new SearchNarrator(algo.search(problem, true), problem, algo.name());
    }

    private static GridSearchProblem problem(String map) {
        return GridSearchProblem.forMap(MapLoader.parse(map));
    }

    @Test
    void derivedPathMatchesTheAlgorithm() {
        for (PlayableLevel level : PlayableLevels.all()) {
            GridSearchProblem problem = GridSearchProblem.forMap(level.map());
            for (SearchAlgorithm algo : SearchAlgorithms.all()) {
                SearchResult<Position> r = algo.search(problem, true);
                SearchNarrator n = new SearchNarrator(r, problem, algo.name());
                assertEquals(r.path(), n.derivedPath(), algo.name() + " on " + level.name());
                assertEquals(r.pathLength(), n.g(problem.goal()), algo.name() + " depth of the exit");
            }
        }
    }

    @Test
    void aStarLineShowsRealValues() {
        SearchNarrator n = narrator(new AStarSearch(), problem("S.E"));
        assertEquals("Starting A* at (0,0). Looking for the exit.", n.narrate(0, 1));
        assertEquals("A* expands (1,0): f = g 1 + h 1 = 2, the lowest on its frontier. 3 cells waiting.", n.narrate(2, 3));
        assertEquals(-1, n.g(new Position(9, 9)));
    }

    @Test
    void eachAlgorithmExplainsItsOwnChoice() {
        for (SearchAlgorithm algo : SearchAlgorithms.all()) {
            String line = narrator(algo, problem("S.E")).narrate(2, 0);
            String expected = switch (algo.name()) {
                case "BFS" -> "BFS takes the oldest cell in its queue: (1,0), 1 moves from the start. 0 cells waiting.";
                case "DFS" -> "DFS dives from the newest cell on its stack: (1,0), depth 1. 0 cells waiting.";
                case "Greedy" -> "Greedy picks the cell that looks closest: (1,0), h = 1. It ignores the 1 moves already paid.";
                default -> "A* expands (1,0): f = g 1 + h 1 = 2, the lowest on its frontier. 0 cells waiting.";
            };
            assertEquals(expected, line);
        }
    }

    @Test
    void outcomeLinesAreHonest() {
        SearchNarrator dfs = narrator(new DepthFirstSearch(), problem("S.E"));
        assertEquals("Path found: 2 moves after expanding 3 cells. It is not guaranteed to be the shortest.", dfs.narrate(4, 0));
        assertTrue(narrator(new AStarSearch(), problem("S.E")).narrate(4, 0).endsWith("It is a shortest path."));
    }

    @Test
    void unreachableGoalSaysSo() {
        SearchNarrator n = narrator(new AStarSearch(), problem("S#E"));
        assertEquals("No path to the exit. I explored 1 cells.", n.narrate(2, 0));
        assertTrue(n.derivedPath().isEmpty());
    }
}
